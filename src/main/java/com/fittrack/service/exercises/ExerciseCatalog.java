package com.fittrack.service.exercises;

import com.fittrack.dto.exercises.Exercise;
import com.fittrack.dto.exercises.ExerciseInput;
import com.fittrack.repository.exercises.ExerciseRepository;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public void create(ExerciseInput input) {
        repository.create(input);
    }

    @Transactional
    public void update(long id, ExerciseInput input) {
        get(id, true);
        repository.update(id, input);
    }

    @Transactional
    public void deactivate(long id) {
        get(id, true);
        repository.deactivate(id);
    }
}
