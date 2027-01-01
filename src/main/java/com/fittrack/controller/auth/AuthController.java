package com.fittrack.controller.auth;

import com.fittrack.dto.common.Alert;
import com.fittrack.service.auth.AccountService;

import org.springframework.security.core.Authentication;

import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public final class AuthController {

    private final AccountService accounts;

    AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/csrf")
    CsrfResponse csrf(CsrfToken token) {
        return new CsrfResponse(token.getHeaderName(), token.getToken());
    }

    @PostMapping("/register")
    ResponseEntity<?> register(@RequestBody Registration input) {
        if (!accounts.register(input.email(), input.password(), input.passwordConfirmation())) {
            return ResponseEntity.badRequest().body(new Alert("Kiểm tra email và mật khẩu (8–128 ký tự, có ít nhất một chữ số và một ký tự đặc biệt)."));
        }
        return ResponseEntity.accepted().body(new Alert("Bạn có thể đăng nhập bằng email và mật khẩu của mình."));
    }

    @GetMapping("/session")
    SessionResponse session(Authentication principal) {
        return new SessionResponse(principal.getName(), principal.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")) ? "ADMIN" : "USER");
    }

    record Registration(String email, String password, String passwordConfirmation) {}
    record CsrfResponse(String headerName, String token) {}
    record SessionResponse(String email, String role) {}
}
