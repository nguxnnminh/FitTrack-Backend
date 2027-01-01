package com.fittrack.controller.exercises;

import com.fittrack.service.exercises.ExerciseCatalog;
import com.fittrack.dto.exercises.Exercise;

import jakarta.validation.constraints.Min;
import org.springframework.web.bind.annotation.*;

@RestController
public class ExerciseController {
    private static final String USER = "/api/v1/exercises";
    private final ExerciseCatalog catalog;

    ExerciseController(ExerciseCatalog catalog) {
        this.catalog = catalog;
    }

    @GetMapping(USER)
    ExerciseCatalog.Page list(@RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "") String muscle, @RequestParam(defaultValue = "") String equipment,
            @RequestParam(defaultValue = "") String difficulty, @RequestParam(defaultValue = "0") @Min(0) int page) {
        return catalog.list(query, muscle, equipment, difficulty, page, false);
    }

    @GetMapping(USER + "/{id}")
    Exercise detail(@PathVariable long id) {
        return catalog.get(id, false);
    }
}
