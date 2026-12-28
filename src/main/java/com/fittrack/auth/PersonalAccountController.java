package com.fittrack.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/account")
final class PersonalAccountController {
    private final PersonalAccountService accounts;

    PersonalAccountController(PersonalAccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/me")
    ResponseEntity<PersonalAccountService.AccountDetails> details(@AuthenticationPrincipal AccountPrincipal principal) {
        return accounts.details(principal).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(401).build());
    }

    @PostMapping("/password")
    ResponseEntity<?> changePassword(@AuthenticationPrincipal AccountPrincipal principal, @RequestBody PasswordInput input,
            HttpServletRequest request, jakarta.servlet.http.HttpServletResponse response) {
        return switch (accounts.changePassword(principal, input.currentPassword(), input.newPassword(),
                input.newPasswordConfirmation())) {
            case CHANGED -> {
                new SecurityContextLogoutHandler().logout(request, response, null);
                yield ResponseEntity.noContent().build();
            }
            case INVALID -> ResponseEntity.badRequest().body(new AuthController.Alert(
                    "Kiểm tra mật khẩu hiện tại, mật khẩu mới và phần xác nhận."));
            case LIMITED -> ResponseEntity.status(429).body(new AuthController.Alert(
                    "Bạn đã thử quá nhiều lần. Vui lòng thử lại sau 15 phút."));
            case STALE -> ResponseEntity.status(401).body(new AuthController.Alert("Vui lòng đăng nhập lại."));
        };
    }

    record PasswordInput(String currentPassword, String newPassword, String newPasswordConfirmation) {}
}
