package com.fittrack.controller.profile;

import com.fittrack.dto.profile.ProfileInput;
import com.fittrack.dto.common.Alert;
import com.fittrack.service.profile.ProfileService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {
    private final ProfileService profiles;
    public ProfileController(ProfileService profiles) { this.profiles = profiles; }

    @GetMapping
    ResponseEntity<?> get(Principal principal) {
        return profiles.read(principal.getName()).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }
    @PostMapping
    ResponseEntity<?> save(Principal principal,@Valid @RequestBody ProfileInput input) {
        if (input.birthDate().isAfter(LocalDate.now().minusYears(18)))
            return ResponseEntity.badRequest().body(new Alert("Hồ sơ kế hoạch dành cho người từ đủ 18 tuổi."));
        profiles.save(principal.getName(),input);
        return ResponseEntity.noContent().build();
    }
}
