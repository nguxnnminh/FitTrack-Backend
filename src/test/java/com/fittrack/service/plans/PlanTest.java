package com.fittrack.service.plans;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.fittrack.service.plans.PlanService.Item;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class PlanTest {
    @Test void unitsAndRange() {
        assertTrue(new Item(1,"MAIN",3,8,10,null,90).matches("REPS"));
        assertFalse(new Item(1,"MAIN",3,10,8,null,90).matches("REPS"));
        assertFalse(new Item(1,"MAIN",3,8,null,45,90).matches("TIME"));
        assertTrue(new Item(1,"MAIN",3,null,null,45,90).matches("TIME"));
    }

    @Test void rejectsFractionalWorkoutTargets() {
        var mapper = new JsonMapper();
        String payload = """
            {"exerciseId":1,"phase":"MAIN","sets":3,"reps":8,"maxReps":10,"rest":90}
            """;
        assertEquals(3, mapper.readValue(payload, Item.class).sets());
        for (String field : new String[]{"\"sets\":3", "\"reps\":8", "\"maxReps\":10"}) {
            String decimal = payload.replace(field, field + ".5");
            assertThrows(JacksonException.class, () -> mapper.readValue(decimal, Item.class));
        }
    }
}
