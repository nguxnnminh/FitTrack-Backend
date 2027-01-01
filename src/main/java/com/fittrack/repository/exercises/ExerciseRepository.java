package com.fittrack.repository.exercises;

import com.fittrack.dto.exercises.Exercise;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class ExerciseRepository {
    private static final String FILTER = """
                WHERE (:admin OR active)
                  AND (LOCATE(:query, name) > 0 OR LOCATE(:query, alias) > 0 OR :query = '')
                  AND (:muscle = '' OR CAST(muscle AS BINARY) = CAST(:muscle AS BINARY))
                  AND (:equipment = '' OR CAST(equipment AS BINARY) = CAST(:equipment AS BINARY)
                       OR FIND_IN_SET(CAST(:equipment AS BINARY), CAST(REPLACE(equipment, ', ', ',') AS BINARY)) > 0)
                  AND (:difficulty = '' OR difficulty = :difficulty)
                """;

    private final JdbcClient jdbc;

    ExerciseRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Exercise> list(String query, String muscle, String equipment, String difficulty, int page, boolean admin) {
        return filter(jdbc.sql("SELECT * FROM exercises " + FILTER + " ORDER BY name, id LIMIT 12 OFFSET :offset"),
                query, muscle, equipment, difficulty, admin).param("offset", (long) page * 12)
                .query(Exercise.class).list();
    }

    public long count(String query, String muscle, String equipment, String difficulty, boolean admin) {
        return filter(jdbc.sql("SELECT COUNT(*) FROM exercises " + FILTER),
                query, muscle, equipment, difficulty, admin).query(Long.class).single();
    }

    private JdbcClient.StatementSpec filter(JdbcClient.StatementSpec statement, String query, String muscle,
            String equipment, String difficulty, boolean admin) {
        return statement.param("admin", admin).param("query", query.strip()).param("muscle", muscle)
                .param("equipment", equipment)
                .param("difficulty", difficulty);
    }

    public Exercise get(long id, boolean admin) {
        return jdbc.sql("SELECT * FROM exercises WHERE id = :id AND (:admin OR active)")
                .param("id", id).param("admin", admin).query(Exercise.class).optional()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

}
