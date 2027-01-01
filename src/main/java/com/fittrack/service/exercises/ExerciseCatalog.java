package com.fittrack.service.exercises;

import com.fittrack.dto.exercises.Exercise;
import com.fittrack.repository.exercises.ExerciseRepository;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ExerciseCatalog {
    public record Page(List<Exercise> items, long total, int page) {}

    private final ExerciseRepository repository;

    ExerciseCatalog(ExerciseRepository repository) {
        this.repository = repository;
    }

    public Page list(String query, String muscle, String equipment, String difficulty, int page, boolean admin) {
        var items = repository.list(query, muscle, equipment, difficulty, page, admin);
        long total = repository.count(query, muscle, equipment, difficulty, admin);
        return new Page(items, total, page);
    }

    public Exercise get(long id, boolean admin) {
        return repository.get(id, admin);
    }
}
