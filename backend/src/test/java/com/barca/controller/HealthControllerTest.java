package com.barca.controller;

import com.barca.utils.Result;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class HealthControllerTest {

    @Test
    void healthReturnsApplicationStatusAndTime() {
        HealthController controller = new HealthController(null);

        Result<Map<String, Object>> result = controller.health();

        assertEquals(200, result.getCode());
        assertEquals("UP", result.getData().get("status"));
        assertNotNull(result.getData().get("time"));
    }
}
