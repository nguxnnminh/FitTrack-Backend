package com.fittrack.controller.exercises;

import com.fittrack.service.exercises.ExerciseCatalog;
import com.fittrack.dto.exercises.Exercise;
import com.fittrack.dto.exercises.ExerciseInput;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class ExerciseController {
    private static final String USER = "/api/v1/exercises";
    private static final String ADMIN = "/api/v1/admin/exercises";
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

    @GetMapping(ADMIN)
    ExerciseCatalog.Page adminList(@RequestParam(defaultValue = "0") @Min(0) int page) {
        return catalog.list("", "", "", "", page, true);
    }

    @PostMapping(ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    void create(@Valid @RequestBody ExerciseInput input) {
        catalog.create(input);
    }

    @PutMapping(ADMIN + "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void update(@PathVariable long id, @Valid @RequestBody ExerciseInput input) {
        catalog.update(id, input);
    }

    @PostMapping(ADMIN + "/{id}/reactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reactivate(@PathVariable long id) {
        catalog.reactivate(id);
    }

    @ExceptionHandler(org.springframework.dao.DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    java.util.Map<String, String> duplicate() {
        return java.util.Map.of("message", "Bài tập đã có cùng tên và thiết bị.");
    }

    @DeleteMapping(ADMIN + "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deactivate(@PathVariable long id) {
        catalog.deactivate(id);
    }
}
