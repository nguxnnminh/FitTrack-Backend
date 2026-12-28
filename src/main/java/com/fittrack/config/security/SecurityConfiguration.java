package com.fittrack.config.security;

import com.fittrack.service.auth.AccountService;
import com.fittrack.service.account.PersonalAccountService;
import com.fittrack.security.auth.AccountPrincipal;
import com.fittrack.security.auth.LoginAttempts;

import java.io.IOException;
import java.time.Clock;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class SecurityConfiguration {

    private static final String AUTH = "/api/v1/auth";
    private static final String LOGIN = AUTH + "/login";

    @Bean
    PasswordEncoder passwordEncoder() {
        return new DelegatingPasswordEncoder("pbkdf2",
                java.util.Map.of("pbkdf2", Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()));
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, PersonalAccountService accounts) throws Exception {
        LoginAttempts attempts = new LoginAttempts(Clock.systemUTC());
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, AUTH + "/csrf", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, AUTH + "/register", LOGIN).permitAll()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) ->
                                error(response, 401, "Vui lòng đăng nhập."))
                        .accessDeniedHandler((request, response, exception) ->
                                error(response, 403, "Yêu cầu không hợp lệ hoặc bạn không có quyền truy cập.")))
                .requestCache(cache -> cache.disable())
                .formLogin(login -> login.loginProcessingUrl(LOGIN)
                        .usernameParameter("email")
                        .successHandler((request, response, authentication) -> {
                            attempts.clearAccount(authentication.getName());
                            response.setStatus(204);
                        })
                        .failureHandler((request, response, exception) -> invalidLogin(response)))
                .logout(logout -> logout.logoutUrl(AUTH + "/logout")
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((request, response, authentication) -> response.setStatus(204)))
                .addFilterAfter(new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws ServletException, IOException {
                        var authentication = SecurityContextHolder.getContext().getAuthentication();
                        if (authentication != null && authentication.getPrincipal() instanceof AccountPrincipal principal
                                && !accounts.isCurrent(principal)) {
                            new SecurityContextLogoutHandler().logout(request, response, authentication);
                            error(response, 401, "Vui lòng đăng nhập lại.");
                            return;
                        }
                        chain.doFilter(request, response);
                    }
                }, SecurityContextHolderFilter.class)
                .addFilterBefore(new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                            FilterChain chain) throws ServletException, IOException {
                        if ("POST".equals(request.getMethod()) && LOGIN.equals(request.getServletPath())) {
                            String email = AccountService.normalizeEmail(request.getParameter("email"));
                            String password = request.getParameter("password");
                            if (email.isEmpty() || email.length() > 254 || password == null || password.length() > 256
                                    || !attempts.reserve(email, request.getRemoteAddr())) {
                                invalidLogin(response);
                                return;
                            }
                        }
                        chain.doFilter(request, response);
                    }
                }, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private static void invalidLogin(HttpServletResponse response) throws IOException {
        error(response, 401, "Email hoặc mật khẩu không đúng.");
    }

    private static void error(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
