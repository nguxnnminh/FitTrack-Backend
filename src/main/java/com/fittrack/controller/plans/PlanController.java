package com.fittrack.controller.plans;

import com.fittrack.service.plans.PlanService;
import com.fittrack.dto.common.Alert;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/workout-plans")
public class PlanController {
    private final PlanService plans;
    public PlanController(PlanService plans) { this.plans = plans; }

    @GetMapping
    Object list(Principal principal) { return plans.list(principal.getName()); }

    @GetMapping("/{id}")
    Object detail(Principal principal,@PathVariable long id) { return plans.get(principal.getName(),id); }

    @PostMapping({"","/{id}/versions"})
    Object save(Principal principal,@PathVariable(required=false) Long id,@Valid @RequestBody PlanService.Input input) {
        return Map.of("id",plans.save(principal.getName(),id,input));
    }

    @PostMapping("/{id}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void archive(Principal principal, @PathVariable long id) {
        plans.archive(principal.getName(), id);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Alert conflict() { return new Alert("Kế hoạch đã thay đổi. Hãy tải lại bản mới nhất."); }
}
