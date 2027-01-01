package com.fittrack.controller.auth;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import jakarta.servlet.ServletContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthenticationIntegrationTests {

    private static final String PASSWORD = "mật khẩu thử nghiệm hợp lệ 1!";
    private static final String AUTH = "/api/v1/auth";
    private final CookieManager cookies = new CookieManager();
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();
    private final ObjectMapper json = new ObjectMapper();

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ServletContext servletContext;

    @Autowired
    private PasswordEncoder encoder;

    @Test
    void acceptsAnExistingPasswordWithoutTheNewRegistrationComposition() throws Exception {
        String email = newEmail();
        String legacyPassword = "mật khẩu cũ hợp lệ";
        jdbc.update("INSERT INTO accounts (email, password_hash, role) VALUES (?, ?, 'USER')",
                email, encoder.encode(legacyPassword));
        try {
            assertThat(login(email, legacyPassword, csrf()).statusCode()).isEqualTo(204);
        } finally {
            jdbc.update("DELETE FROM accounts WHERE email = ?", email);
        }
    }

    @Test
    void enforcesCsrfAndRoleAndInvalidatesSessionOnLogout() throws Exception {
        String email = newEmail();
        assertThat(servletContext.getSessionTimeout()).isEqualTo(30);
        assertThat(get(AUTH + "/session").statusCode()).isEqualTo(401);
        assertThat(client.send(registration(email, PASSWORD, null), HttpResponse.BodyHandlers.ofString())
                .statusCode()).isEqualTo(403);
        String token = csrf();
        HttpResponse<String> registration = client.send(registration(email.toUpperCase(), PASSWORD, token),
                HttpResponse.BodyHandlers.ofString());
        assertThat(registration.statusCode()).isEqualTo(202);

        var account = jdbc.queryForMap("SELECT role, password_hash, email_verified FROM accounts WHERE email = ?", email);
        assertThat(account.get("role")).isEqualTo("USER");
        assertThat(account.get("email_verified")).isEqualTo(false);
        assertThat(account.get("password_hash").toString()).startsWith("{pbkdf2}").doesNotContain(PASSWORD);
        String beforeLogin = sessionId();
        var login = login(email, PASSWORD, token);
        assertThat(login.statusCode()).isEqualTo(204);
        String afterLogin = sessionId();
        assertThat(afterLogin).isNotEqualTo(beforeLogin);
        assertThat(login.headers().allValues("Set-Cookie").toString()).contains("HttpOnly", "SameSite=Lax");
        assertThat(get(AUTH + "/session").body()).contains(email);
        assertThat(get("/api/v1/admin/accounts").statusCode()).isEqualTo(403);
        assertThat(post("/logout", "", null, "text/plain").statusCode()).isEqualTo(403);
        assertThat(post("/logout", "", "invalid-token", "text/plain").statusCode()).isEqualTo(403);
        assertThat(post("/logout", "", csrf(), "text/plain").statusCode()).isEqualTo(204);
        assertThat(get(AUTH + "/session").statusCode()).isEqualTo(401);
        var replay = HttpClient.newHttpClient().send(request(AUTH + "/session")
                .header("Cookie", "JSESSIONID=" + afterLogin).GET().build(), HttpResponse.BodyHandlers.ofString());
        assertThat(replay.statusCode()).isEqualTo(401);
    }

    @Test
    void acceptsOneConcurrentRegistrationAndRejectsInvalidInput() throws Exception {
        String email = newEmail();
        String token = csrf();
        assertThat(client.send(registration("invalid", PASSWORD, token), HttpResponse.BodyHandlers.ofString())
                .statusCode()).isEqualTo(400);
        assertThat(client.send(registration(email, "aaaaa1!", token), HttpResponse.BodyHandlers.ofString())
                .statusCode()).isEqualTo(400);
        assertThat(client.send(registration(email, "a".repeat(127) + "1!", token), HttpResponse.BodyHandlers.ofString())
                .statusCode()).isEqualTo(400);
        assertThat(post("/register", json.writeValueAsString(Map.of(
                "email", email, "password", PASSWORD, "passwordConfirmation", "different")),
                token, "application/json").statusCode()).isEqualTo(400);
        for (String invalid : new String[] {"aaaaaaaa1", "aaaaaaaa!"}) {
            assertThat(client.send(registration(email, invalid, token), HttpResponse.BodyHandlers.ofString())
                    .statusCode()).isEqualTo(400);
        }
        var first = client.sendAsync(registration(email, "aaaaaa1!", token), HttpResponse.BodyHandlers.ofString());
        var second = client.sendAsync(registration(email.toUpperCase(), "é".repeat(126) + "٣!", token),
                HttpResponse.BodyHandlers.ofString());
        CompletableFuture.allOf(first, second).join();
        assertThat(first.join().statusCode()).isEqualTo(202);
        assertThat(second.join().statusCode()).isEqualTo(202);
        assertThat(first.join().body()).isEqualTo(second.join().body());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM accounts WHERE email = ?", Integer.class, email))
                .isEqualTo(1);
    }

    @Test
    void returnsTheSameFailureAndBlocksTheSixthAttempt() throws Exception {
        String email = newEmail();
        String token = csrf();
        assertThat(client.send(registration(email, PASSWORD, token), HttpResponse.BodyHandlers.ofString())
                .statusCode()).isEqualTo(202);
        String generic = login(newEmail(), PASSWORD, token).body();
        for (int attempt = 0; attempt < 5; attempt++) {
            var failure = login(email, "wrong-password", token);
            assertThat(failure.statusCode()).isEqualTo(401);
            assertThat(failure.body()).isEqualTo(generic);
        }
        assertThat(login(email, PASSWORD, token).statusCode()).isEqualTo(401);
        String disabled = newEmail();
        assertThat(client.send(registration(disabled, PASSWORD, token), HttpResponse.BodyHandlers.ofString())
                .statusCode()).isEqualTo(202);
        jdbc.update("UPDATE accounts SET enabled = FALSE WHERE email = ?", disabled);
        var failure = login(disabled, PASSWORD, token);
        assertThat(failure.statusCode()).isEqualTo(401);
        assertThat(failure.body()).isEqualTo(generic);
    }

    @Test
    void exerciseCatalogFiltersAndProtectsManagement() throws Exception {
        String exercises = "/api/v1/exercises";
        String admin = "/api/v1/admin/exercises";
        assertThat(get(exercises).statusCode()).isEqualTo(401);
        String email = newEmail();
        String token = csrf();
        assertThat(client.send(registration(email, PASSWORD, token), HttpResponse.BodyHandlers.ofString())
                .statusCode()).isEqualTo(202);
        assertThat(login(email, PASSWORD, token).statusCode()).isEqualTo(204);
        assertThat(get(admin).statusCode()).isEqualTo(403);
        assertThat(exerciseWrite(admin, "POST", csrf(), "{}").statusCode()).isEqualTo(403);

        var first = json.readTree(get(exercises).body());
        var second = json.readTree(get(exercises + "?page=1").body());
        assertThat(first.get("items").size()).isEqualTo(12);
        assertThat(second.get("items").size()).isGreaterThanOrEqualTo(4);
        for (var item : first.get("items")) {
            for (var later : second.get("items")) {
                assertThat(item.get("id")).isNotEqualTo(later.get("id"));
            }
        }
        String fixture = "Kéo xà " + UUID.randomUUID();
        jdbc.update("""
                INSERT INTO exercises (name, alias, muscle, secondary_muscles, equipment, difficulty,
                                       tracking, bodyweight, instructions, safety, animation_slug)
                VALUES (?, ?, 'Lưng/xô', 'Tay trước', 'Pull-up bar', '3',
                        'REPS', TRUE, 'Hướng dẫn tổng hợp', 'Lưu ý tổng hợp', 'pull-up')
                """, fixture, fixture);
        try {
            String search = "?query=" + URLEncoder.encode(fixture, StandardCharsets.UTF_8)
                    + "&muscle=" + URLEncoder.encode("Lưng/xô", StandardCharsets.UTF_8)
                    + "&equipment=" + URLEncoder.encode("Pull-up bar", StandardCharsets.UTF_8) + "&difficulty=3";
            var filtered = json.readTree(get(exercises + search).body());
            assertThat(filtered.get("total").asLong()).isEqualTo(1);
            assertThat(filtered.get("items").get(0).get("animationSlug").asText()).isEqualTo("pull-up");
            var mismatch = json.readTree(get(exercises + search.replace("difficulty=3", "difficulty=1")).body());
            assertThat(mismatch.get("total").asLong()).isZero();
        } finally {
            jdbc.update("DELETE FROM exercises WHERE name = ?", fixture);
        }

        assertThat(post("/logout", "", csrf(), "text/plain").statusCode()).isEqualTo(204);
        jdbc.update("UPDATE accounts SET role = 'ADMIN' WHERE email = ?", email);
        assertThat(login(email, PASSWORD, csrf()).statusCode()).isEqualTo(204);
        assertThat(exerciseWrite(admin, "POST", null, "{}").statusCode()).isEqualTo(403);
        assertThat(exerciseWrite(admin, "POST", csrf(), "{}").statusCode()).isEqualTo(400);

        String name = "integration-" + UUID.randomUUID();
        Map<String, Object> input = new java.util.HashMap<>(Map.of("name", name, "alias", name,
                "muscle", "Tim mạch", "secondaryMuscles", "", "equipment", "Bodyweight",
                "difficulty", "1", "tracking", "TIME", "bodyweight", true,
                "instructions", "Hướng dẫn tổng hợp", "safety", "Lưu ý tổng hợp"));
        for (String invalid : List.of("0", "6")) {
            input.put("difficulty", invalid);
            assertThat(exerciseWrite(admin, "POST", csrf(), json.writeValueAsString(input)).statusCode()).isEqualTo(400);
        }
        input.put("difficulty", "1");
        assertThat(exerciseWrite(admin, "POST", csrf(), json.writeValueAsString(input)).statusCode()).isEqualTo(201);
        long id = jdbc.queryForObject("SELECT id FROM exercises WHERE name = ?", Long.class, name);
        // Model a historical reference without creating a table for the future workout module.
        String historyLookup = """
                WITH history AS (SELECT ? AS exercise_id, ? AS recorded_reps)
                SELECT h.recorded_reps FROM history h JOIN exercises e ON e.id = h.exercise_id
                """;
        try {
            assertThat(jdbc.queryForObject(historyLookup, Integer.class, id, 12)).isEqualTo(12);
            input.put("instructions", "Hướng dẫn đã sửa");
            assertThat(exerciseWrite(admin + "/" + id, "PUT", csrf(), json.writeValueAsString(input))
                    .statusCode()).isEqualTo(204);
            assertThat(get(exercises + "/" + id).body()).contains("Hướng dẫn đã sửa");
            var cardio = json.readTree(get(exercises + "?query=" + name + "&muscle="
                    + URLEncoder.encode("Tim mạch", StandardCharsets.UTF_8)).body());
            assertThat(cardio.get("items").get(0).get("id").asLong()).isEqualTo(id);
            assertThat(exerciseWrite(admin + "/" + id, "DELETE", csrf(), "").statusCode()).isEqualTo(204);
            assertThat(get(exercises + "/" + id).statusCode()).isEqualTo(404);
            assertThat(jdbc.queryForObject("SELECT active FROM exercises WHERE id = ?", Boolean.class, id)).isFalse();
            assertThat(jdbc.queryForObject(historyLookup, Integer.class, id, 12)).isEqualTo(12);
        } finally {
            jdbc.update("DELETE FROM exercises WHERE id = ?", id);
            jdbc.update("DELETE FROM accounts WHERE email = ?", email);
        }
    }

    private HttpResponse<String> exerciseWrite(String path, String method, String token, String body) throws Exception {
        var builder = request(path).header("Content-Type", "application/json");
        if (token != null) builder.header("X-CSRF-TOKEN", token);
        return client.send(builder.method(method, HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private String newEmail() {
        return "test-" + UUID.randomUUID() + "@example.test";
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(request(path).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private String csrf() throws Exception {
        var response = get(AUTH + "/csrf");
        assertThat(response.statusCode()).isEqualTo(200);
        return json.readTree(response.body()).get("token").asText();
    }

    private HttpRequest registration(String email, String password, String token) throws Exception {
        return postRequest("/register", json.writeValueAsString(Map.of("email", email, "password", password,
                "passwordConfirmation", password, "role", "ADMIN")), token, "application/json");
    }

    private HttpResponse<String> login(String email, String password, String token) throws Exception {
        return post("/login", "email=" + URLEncoder.encode(email, StandardCharsets.UTF_8) + "&password="
                + URLEncoder.encode(password, StandardCharsets.UTF_8), token, "application/x-www-form-urlencoded");
    }

    private HttpResponse<String> post(String path, String body, String token, String type) throws Exception {
        return client.send(postRequest(path, body, token, type), HttpResponse.BodyHandlers.ofString());
    }

    private HttpRequest postRequest(String path, String body, String token, String type) {
        var builder = request(AUTH + path).header("Content-Type", type);
        if (token != null) {
            builder.header("X-CSRF-TOKEN", token);
        }
        return builder.POST(HttpRequest.BodyPublishers.ofString(body)).build();
    }

    private String sessionId() {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals("JSESSIONID"))
                .findFirst().orElseThrow().getValue();
    }
}
