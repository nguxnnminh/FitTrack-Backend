package com.fittrack.service.plans;

import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

@Service
@Transactional
public class PlanService {
    private final JdbcTemplate db;
    public PlanService(JdbcTemplate db) { this.db = db; }

    public record Input(@NotBlank @Size(max=100) String name,
        @Min(1) @Max(7) Integer sessionsPerWeek,
        @NotNull @Size(max=7) List<@NotNull @Valid Day> days) {}
    public record Day(@Min(1) @Max(7) int day,
        @NotBlank @Size(max=100) String name,
        @NotEmpty @Size(max=30) List<@NotNull @Valid Item> items) {}
    public record Item(@Positive long exerciseId,
        @NotNull @Pattern(regexp="WARMUP|MAIN|COOLDOWN") String phase,
        @JsonDeserialize(using=WholeNumber.class) @Min(1) @Max(20) int sets,
        @JsonDeserialize(using=WholeNumber.class) @Min(1) @Max(999) Integer reps,
        @JsonDeserialize(using=WholeNumber.class) @Max(999) Integer maxReps, @Min(1) @Max(3600) Integer seconds,
        @Min(0) @Max(3600) int rest) {
        boolean matches(String tracking) {
            return "TIME".equals(tracking) ? seconds != null && reps == null && maxReps == null
                : reps != null && seconds == null && (maxReps == null || maxReps >= reps);
        }
    }

    public static final class WholeNumber extends ValueDeserializer<Integer> {
        @Override
        public Integer deserialize(JsonParser parser, DeserializationContext context) {
            if (!parser.hasToken(JsonToken.VALUE_NUMBER_INT)) {
                return context.reportInputMismatch(Integer.class, "Expected a JSON integer");
            }
            return parser.getIntValue();
        }
    }

    private Map<String,Object> owner(String email) {
        return db.queryForList("""
            SELECT a.id,p.goal,p.experience FROM accounts a JOIN profiles p ON a.id=p.account_id
            WHERE a.email=? AND a.role='USER' AND a.enabled
            """,email).stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    public List<Map<String,Object>> list(String email) {
        return db.queryForList("""
            SELECT p.id,p.name,p.version_number AS version FROM workout_plans p
            WHERE account_id=? AND p.archived_at IS NULL AND NOT EXISTS (SELECT 1 FROM workout_plans n WHERE n.previous_version_id=p.id)
            ORDER BY p.id DESC
            """,owner(email).get("id"));
    }

    private Map<String,Object> version(Object account, long id) {
        return db.queryForList("""
            SELECT id,name,goal_snapshot AS goal,experience_snapshot AS experience,version_number AS version
            FROM workout_plans WHERE account_id=? AND id=?
            """,account,id).stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Map<String,Object> lockVersion(Object account, long id) {
        return db.queryForList("""
            SELECT goal_snapshot AS goal, experience_snapshot AS experience, version_number AS version, archived_at
            FROM workout_plans WHERE account_id=? AND id=? FOR UPDATE
            """, account, id).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public void archive(String email, long id) {
        var account = owner(email).get("id");
        var plan = lockVersion(account, id);
        if (plan.get("archived_at") != null) return;
        if (!db.queryForList("SELECT id FROM workout_plans WHERE previous_version_id=? FOR UPDATE", id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        db.update("UPDATE workout_plans SET archived_at=UTC_TIMESTAMP(6) WHERE id=?", id);
    }

    public Map<String,Object> get(String email,long id) {
        var plan = version(owner(email).get("id"),id);
        var days = db.queryForList("SELECT id,day_number AS day,name FROM plan_days WHERE plan_id=? ORDER BY day_number",id);
        for (var day : days) {
            day.put("items",db.queryForList("""
                SELECT pe.exercise_id AS exerciseId,pe.phase,pe.target_sets AS sets,pe.target_reps AS reps,
                pe.max_reps AS maxReps,pe.target_seconds AS seconds,pe.rest_seconds AS rest,e.name,e.muscle,e.active
                FROM plan_exercises pe JOIN exercises e ON e.id=pe.exercise_id
                WHERE plan_day_id=? ORDER BY pe.position
                """,day.get("id")));
        }
        plan.put("days",days);
        return plan;
    }

    private long insertedId() {
        return db.queryForObject("SELECT LAST_INSERT_ID()",Long.class);
    }

    private void checkExerciseDuplicates(Long previous, Day day) {
        var occurrences = new HashMap<Long,Integer>();
        for (Item item : day.items()) {
            int count = occurrences.merge(item.exerciseId(), 1, Integer::sum);
            if (count == 1) continue;
            int previousCount = previous == null ? 0 : db.queryForObject("""
                SELECT COUNT(*) FROM plan_exercises x JOIN plan_days d ON d.id=x.plan_day_id
                WHERE d.plan_id=? AND d.day_number=? AND x.exercise_id=?
                """, Integer.class, previous, day.day(), item.exerciseId());
            if (count > previousCount) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    public long save(String email, Long previous, Input input) {
        var user = owner(email);
        var base = previous == null ? user : lockVersion(user.get("id"), previous);
        if (base.get("archived_at") != null) throw new ResponseStatusException(HttpStatus.CONFLICT);
        if (input.sessionsPerWeek() != null && input.sessionsPerWeek() != input.days().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        input.days().forEach(day -> checkExerciseDuplicates(previous, day));
        int number = previous == null ? 1 : ((Number)base.get("version")).intValue()+1;
        db.update("""
            INSERT INTO workout_plans(account_id,name,goal_snapshot,experience_snapshot,previous_version_id,version_number)
            VALUES (?,?,?,?,?,?)
            """,user.get("id"),input.name().strip(),base.get("goal"),base.get("experience"),previous,number);
        long id = insertedId();
        var seen = new HashSet<Integer>();
        for (Day day : input.days()) {
            if (!seen.add(day.day())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            db.update("INSERT INTO plan_days(plan_id,day_number,name) VALUES (?,?,?)",id,day.day(),day.name().strip());
            long dayId = insertedId();
            int index = 0;
            var retained = new HashMap<Item,Integer>();
            for (Item item : day.items()) {
                var rows = db.queryForList("SELECT tracking,active FROM exercises WHERE id=? FOR SHARE",item.exerciseId());
                if (rows.isEmpty() || !item.matches(rows.getFirst().get("tracking").toString()))
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                if (!Boolean.parseBoolean(rows.getFirst().get("active").toString())) {
                    int count = db.queryForObject("""
                        SELECT COUNT(*) FROM plan_exercises x JOIN plan_days d ON d.id=x.plan_day_id
                        WHERE d.plan_id=? AND d.day_number=? AND x.exercise_id=? AND x.phase=? AND x.target_sets=?
                        AND x.target_reps <=> ? AND x.max_reps <=> ? AND x.target_seconds <=> ? AND x.rest_seconds=?
                        """,Integer.class,previous,day.day(),item.exerciseId(),item.phase(),item.sets(),item.reps(),item.maxReps(),item.seconds(),item.rest());
                    if (retained.merge(item,1,Integer::sum)>count) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                }
                db.update("""
                    INSERT INTO plan_exercises(plan_day_id,exercise_id,position,phase,target_sets,target_reps,max_reps,target_seconds,rest_seconds)
                    VALUES (?,?,?,?,?,?,?,?,?)
                    """,dayId,item.exerciseId(),++index,item.phase(),item.sets(),item.reps(),item.maxReps(),item.seconds(),item.rest());
            }
        }
        return id;
    }
}
