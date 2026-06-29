package io.github.michdo93.openhab.testsuite.backend.controller;

import io.github.michdo93.openhab.OpenHABClient;
import io.github.michdo93.openhab.testsuite.backend.model.ConnectRequest;
import io.github.michdo93.openhab.testsuite.backend.service.TesterFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Verifies openHAB credentials and returns connection status.
 *
 * <p>{@code POST /api/connect}
 */
@RestController
@RequestMapping("/api/connect")
public class ConnectController {

    private final TesterFactory factory;

    public ConnectController(TesterFactory factory) {
        this.factory = factory;
    }

    /**
     * Tries to build and log in a client with the supplied credentials.
     *
     * @return {@code { loggedIn: bool, isCloud: bool }} on success,
     *         {@code { loggedIn: false, error: string }} on failure
     */
    @PostMapping
    public ResponseEntity<?> connect(@RequestBody ConnectRequest req) {
        try {
            OpenHABClient client = factory.buildClient(req);
            return ResponseEntity.ok(Map.of(
                "loggedIn", client.isLoggedIn(),
                "isCloud",  client.isCloud()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "loggedIn", false,
                "isCloud",  false,
                "error",    e.getMessage() != null ? e.getMessage() : "Unknown error"
            ));
        }
    }
}
