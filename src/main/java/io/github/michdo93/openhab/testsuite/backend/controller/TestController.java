package io.github.michdo93.openhab.testsuite.backend.controller;

import io.github.michdo93.openhab.OpenHABClient;
import io.github.michdo93.openhab.OpenHABException;
import io.github.michdo93.openhab.testsuite.backend.model.TestRequest;
import io.github.michdo93.openhab.testsuite.backend.service.TesterFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

/**
 * Runs a single test-suite method and returns the result.
 *
 * <p>{@code POST /api/test}
 *
 * <p>Request body:
 * <pre>
 * {
 *   "url":      "https://myopenhab.org",
 *   "username": "user@example.com",
 *   "password": "secret",
 *   "tester":   "ItemTester",
 *   "method":   "testSwitch",
 *   "params":   ["MySwitch", "ON", "ON", 10]
 * }
 * </pre>
 *
 * <p>Response:
 * <pre>
 * { "result": true, "output": "OK: MySwitch reached state ON" }
 * </pre>
 */
@RestController
@RequestMapping("/api/test")
public class TestController {

    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    private final TesterFactory factory;

    public TestController(TesterFactory factory) {
        this.factory = factory;
    }

    @PostMapping
    public ResponseEntity<?> runTest(@RequestBody TestRequest req) {

        // ── Validate ──────────────────────────────────────────────────────────
        if (req.getTester() == null || req.getTester().isBlank())
            return ResponseEntity.badRequest().body(Map.of("error", "tester is required"));
        if (req.getMethod() == null || req.getMethod().isBlank())
            return ResponseEntity.badRequest().body(Map.of("error", "method is required"));

        // ── Build client ──────────────────────────────────────────────────────
        OpenHABClient client;
        try {
            client = factory.buildClient(req);
            if (!client.isLoggedIn()) {
                return ResponseEntity.status(401).body(
                    Map.of("error", "Could not connect to openHAB — check credentials"));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.warn("Client creation failed: {}", e.getMessage());
            return ResponseEntity.status(502).body(
                Map.of("error", "Connection failed: " + e.getMessage()));
        }

        // ── Instantiate tester ────────────────────────────────────────────────
        Object tester;
        try {
            tester = factory.buildTester(req.getTester(), client);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }

        // ── Execute method, capturing System.out / System.err ─────────────────
        List<Object> params = req.getParams() != null ? req.getParams() : List.of();

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream capture = new PrintStream(buf);

        Object result;
        try {
            System.setOut(capture);
            System.setErr(capture);
            result = factory.invoke(tester, req.getMethod(), params);
        } catch (NoSuchMethodException e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", "Method '" + req.getMethod() + "' not found on " + req.getTester()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                Map.of("error", "Wrong arguments: " + e.getMessage()));
        } catch (OpenHABException e) {
            log.warn("{}.{}() openHAB error: {}", req.getTester(), req.getMethod(), e.getMessage());
            return ResponseEntity.status(502).body(
                Map.of("error", "openHAB error: " + e.getMessage()));
        } catch (Exception e) {
            log.error("{}.{}() failed", req.getTester(), req.getMethod(), e);
            return ResponseEntity.status(500).body(
                Map.of("error", e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
            capture.flush();
        }

        String output = buf.toString().trim();
        log.info("{}.{}({}) → {}", req.getTester(), req.getMethod(), params, result);

        return ResponseEntity.ok(Map.of(
            "result", result != null ? result : false,
            "output", output
        ));
    }
}
