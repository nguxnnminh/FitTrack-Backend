package com.fittrack.service.exercises;

import com.fittrack.dto.exercises.Exercise;
import com.fittrack.dto.exercises.ExerciseInput;
import com.fittrack.repository.exercises.ExerciseRepository;

import java.util.List;
import java.util.Set;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExerciseCatalog {
    public record Page(List<Exercise> items, long total, int page) {}

    private final ExerciseRepository repository;
    private final Set<String> media;

    private static Set<String> loadMedia() {
        try {
            return Set.copyOf(new ClassPathResource("exercise-media.txt")
                    .getContentAsString(StandardCharsets.UTF_8).lines().toList());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load exercise media catalog", e);
        }
    }

    private void validateMedia(ExerciseInput input) {
        if (input.media() != null && !input.media().isEmpty() && !media.contains(input.media())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nguồn minh họa không hợp lệ.");
        }
    }

    ExerciseCatalog(ExerciseRepository repository) {
        this.repository = repository;
        this.media = loadMedia();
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
        validateMedia(input);
        repository.create(input);
    }

    @Transactional
    public void update(long id, ExerciseInput input) {
        get(id, true);
        validateMedia(input);
        repository.update(id, input);
    }

    @Transactional
    public void reactivate(long id) {
        get(id, true);
        repository.reactivate(id);
    }

    @Transactional
    public void deactivate(long id) {
        get(id, true);
        repository.deactivate(id);
    }
}
