package com.fittrack.repository.exercises;

import com.fittrack.dto.exercises.Exercise;
import com.fittrack.dto.exercises.ExerciseInput;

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

    public void create(ExerciseInput input) {
        fields(jdbc.sql("""
                INSERT INTO exercises (name, alias, muscle, secondary_muscles, equipment, difficulty,
                                       tracking, bodyweight, instructions, safety)
                VALUES (:name, :alias, :muscle, :secondaryMuscles, :equipment, :difficulty,
                        :tracking, :bodyweight, :instructions, :safety)
                """), input).update();
    }

    public void update(long id, ExerciseInput input) {
        fields(jdbc.sql("""
                UPDATE exercises SET animation_slug = CASE WHEN BINARY name = BINARY :name
                    AND BINARY equipment = BINARY :equipment THEN animation_slug ELSE NULL END,
                    name = :name, alias = :alias, muscle = :muscle,
                    secondary_muscles = :secondaryMuscles, equipment = :equipment, difficulty = :difficulty,
                    tracking = :tracking, bodyweight = :bodyweight, instructions = :instructions, safety = :safety WHERE id = :id
                """), input).param("id", id).update();
    }

    public void deactivate(long id) {
        jdbc.sql("UPDATE exercises SET active = FALSE WHERE id = :id").param("id", id).update();
    }

    private JdbcClient.StatementSpec fields(JdbcClient.StatementSpec statement, ExerciseInput input) {
        return statement.param("name", input.name().strip().replaceAll("(?U)\\s+", " ").strip()).param("alias", input.alias().strip())
                .param("muscle", input.muscle()).param("secondaryMuscles", input.secondaryMuscles())
                .param("equipment", input.equipment()).param("difficulty", input.difficulty())
                .param("tracking", input.tracking()).param("bodyweight", input.bodyweight())
                .param("instructions", input.instructions()).param("safety", input.safety());
    }
}
