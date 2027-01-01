package com.fittrack.controller.account;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PersonalAccountIntegrationTests {

    private static final String OLD = "synthetic current password 1!";
    private static final String NEXT = "  mật khẩu mới an toàn 1!  ";
    private static final String ACCOUNT = "/api/v1/account";
    private static final String AUTH = "/api/v1/auth";
    private final ObjectMapper json = new ObjectMapper();

    @LocalServerPort
    private int port;

    @Test
    void changesOnlyOwnPasswordAndRevokesBothSessions() throws Exception {
        try (Browser first = new Browser(); Browser second = new Browser(); Browser other = new Browser()) {
            assertThat(first.get(ACCOUNT + "/me").statusCode()).isEqualTo(401);
            String email = first.register();
            String otherEmail = other.register();
            assertThat(first.login(email, OLD)).isEqualTo(204);
            assertThat(second.login(email, OLD)).isEqualTo(204);
            assertThat(other.login(otherEmail, OLD)).isEqualTo(204);

            assertThat(json.readTree(first.get(ACCOUNT + "/me").body()).get("email").asString()).isEqualTo(email);
            assertThat(json.readTree(other.get(ACCOUNT + "/me").body()).get("emailVerified").asBoolean()).isFalse();
            assertThat(first.change(OLD, NEXT, NEXT, null, otherEmail).statusCode()).isEqualTo(403);
            assertThat(first.change(OLD, NEXT, NEXT, "invalid", otherEmail).statusCode()).isEqualTo(403);
            String csrf = first.csrf();
            assertThat(first.change(OLD, OLD, OLD, csrf, otherEmail).statusCode()).isEqualTo(400);
            assertThat(first.change(OLD, NEXT, "different", csrf, otherEmail).statusCode()).isEqualTo(400);
            assertThat(first.change(OLD, "aaaaa1!", "aaaaa1!", csrf, otherEmail).statusCode()).isEqualTo(400);
            assertThat(first.change(OLD, ("a".repeat(127) + "1!"), ("a".repeat(127) + "1!"), csrf, otherEmail).statusCode()).isEqualTo(400);
            for (String invalid : new String[] {"aaaaaaaa1", "aaaaaaaa!"}) {
                assertThat(first.change(OLD, invalid, invalid, csrf, otherEmail).statusCode()).isEqualTo(400);
            }
            assertThat(first.change(OLD, NEXT, NEXT, csrf, otherEmail).statusCode()).isEqualTo(204);

            assertThat(first.get(ACCOUNT + "/me").statusCode()).isEqualTo(401);
            assertThat(second.get(AUTH + "/session").statusCode()).isEqualTo(401);
            assertThat(other.get(ACCOUNT + "/me").statusCode()).isEqualTo(200);
            assertThat(first.login(email, OLD)).isEqualTo(401);
            assertThat(first.login(email, NEXT)).isEqualTo(204);
            try (Browser clean = new Browser()) {
                assertThat(clean.login(otherEmail, OLD)).isEqualTo(204);
            }
        }
    }

    @Test
    void limitsWrongConfirmationsAcrossSessions() throws Exception {
        try (Browser first = new Browser(); Browser second = new Browser()) {
            String email = first.register();
            assertThat(first.login(email, OLD)).isEqualTo(204);
            assertThat(second.login(email, OLD)).isEqualTo(204);
            String csrf = first.csrf();
            for (int attempt = 0; attempt < 5; attempt++) {
                assertThat(first.change("wrong password", NEXT, NEXT, csrf, email).statusCode()).isEqualTo(400);
            }
            assertThat(second.change(OLD, NEXT, NEXT, second.csrf(), email).statusCode()).isEqualTo(429);
        }
    }

    @Test
    void concurrentChangesAllowOnlyOneWinnerAndEnforceValidBoundaries() throws Exception {
        try (Browser first = new Browser(); Browser second = new Browser(); Browser clean = new Browser()) {
            String email = first.register();
            assertThat(first.login(email, OLD)).isEqualTo(204);
            assertThat(second.login(email, OLD)).isEqualTo(204);
            String minimum = "aaaaaa1!";
            String maximum = ("😀".repeat(126) + "٣!");
            var a = first.client.sendAsync(first.changeRequest(OLD, minimum, minimum, first.csrf(), email),
                    HttpResponse.BodyHandlers.ofString());
            var b = second.client.sendAsync(second.changeRequest(OLD, maximum, maximum, second.csrf(), email),
                    HttpResponse.BodyHandlers.ofString());
            CompletableFuture.allOf(a, b).join();
            int statusA = a.join().statusCode();
            int statusB = b.join().statusCode();
            assertThat(java.util.List.of(statusA, statusB)).containsExactlyInAnyOrder(204, 401);
            assertThat(clean.login(email, statusA == 204 ? minimum : maximum)).isEqualTo(204);
            String winner = statusA == 204 ? minimum : maximum;
            String remainingBoundary = statusA == 204 ? maximum : minimum;
            assertThat(clean.change(winner, remainingBoundary, remainingBoundary, clean.csrf(), email).statusCode())
                    .isEqualTo(204);
            assertThat(clean.login(email, remainingBoundary)).isEqualTo(204);
        }
    }

    private final class Browser implements AutoCloseable {
        private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();

        String register() throws Exception {
            String email = "account-" + UUID.randomUUID() + "@example.test";
            var response = client.send(post(AUTH + "/register", json.writeValueAsString(Map.of(
                    "email", email, "password", OLD, "passwordConfirmation", OLD)), csrf(), "application/json"),
                    HttpResponse.BodyHandlers.ofString());
            assertThat(response.statusCode()).isEqualTo(202);
            return email;
        }

        int login(String email, String password) throws Exception {
            String form = "email=" + URLEncoder.encode(email, StandardCharsets.UTF_8)
                    + "&password=" + URLEncoder.encode(password, StandardCharsets.UTF_8);
            return client.send(post(AUTH + "/login", form, csrf(), "application/x-www-form-urlencoded"),
                    HttpResponse.BodyHandlers.ofString()).statusCode();
        }

        String csrf() throws Exception {
            var response = get(AUTH + "/csrf");
            assertThat(response.statusCode()).isEqualTo(200);
            return json.readTree(response.body()).get("token").asString();
        }

        HttpResponse<String> get(String path) throws Exception {
            return client.send(request(path).GET().build(), HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> change(String current, String next, String confirmation, String csrf, String email)
                throws Exception {
            return client.send(changeRequest(current, next, confirmation, csrf, email),
                    HttpResponse.BodyHandlers.ofString());
        }

        HttpRequest changeRequest(String current, String next, String confirmation, String csrf, String email) {
            return post(ACCOUNT + "/password", json.writeValueAsString(Map.of("currentPassword", current,
                    "newPassword", next, "newPasswordConfirmation", confirmation, "email", email)),
                    csrf, "application/json");
        }

        private HttpRequest post(String path, String body, String csrf, String type) {
            var builder = request(path).header("Content-Type", type);
            if (csrf != null) {
                builder.header("X-CSRF-TOKEN", csrf);
            }
            return builder.POST(HttpRequest.BodyPublishers.ofString(body)).build();
        }

        private HttpRequest.Builder request(String path) {
            return HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path));
        }

        @Override
        public void close() {
            client.close();
        }
    }
}
