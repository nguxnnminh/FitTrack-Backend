package com.fittrack.auth;

import java.security.Principal;

import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
final class AuthController {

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
            return ResponseEntity.badRequest().body(new Alert("Kiểm tra email và mật khẩu (15–128 ký tự)."));
        }
        return ResponseEntity.accepted().body(new Alert("Bạn có thể đăng nhập bằng email và mật khẩu của mình."));
    }

    @GetMapping("/session")
    SessionResponse session(Principal principal) {
        return new SessionResponse(principal.getName());
    }

    record Registration(String email, String password, String passwordConfirmation) {}
    record CsrfResponse(String headerName, String token) {}
    record SessionResponse(String email) {}
    record Alert(String message) {}
}
