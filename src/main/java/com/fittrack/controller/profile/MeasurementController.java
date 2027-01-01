package com.fittrack.controller.profile;

import com.fittrack.dto.profile.Measurement;
import com.fittrack.service.profile.MeasurementService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/measurements")
public class MeasurementController {
    private final MeasurementService measurements;

    public MeasurementController(MeasurementService measurements) {
        this.measurements = measurements;
    }

    @GetMapping
    List<Measurement> history(Principal principal) {
        return measurements.history(principal.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void recordMeasurement(Principal principal, @Valid @RequestBody Measurement input) {
        measurements.recordMeasurement(principal.getName(), input);
    }
}
