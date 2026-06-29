package io.github.michdo93.openhab.testsuite.backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Wake-up / health-check endpoint used by the frontend
 * to detect when the Render.com Free Tier container has started.
 */
@RestController
public class HealthController {

    @GetMapping("/")
    public Map<String, String> health() {
        return Map.of(
            "status",  "ok",
            "service", "java-openhab-test-suite-backend"
        );
    }
}
