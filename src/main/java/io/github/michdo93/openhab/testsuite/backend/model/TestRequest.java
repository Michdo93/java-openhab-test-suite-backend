package io.github.michdo93.openhab.testsuite.backend.model;

import java.util.List;

/**
 * Request body sent by the frontend to {@code POST /api/test}.
 * <p>
 * The backend is fully stateless — credentials and test parameters
 * are carried on every request.
 */
public class TestRequest {

    // ── Connection credentials ────────────────────────────────────────────────
    private String url;
    private String username;
    private String password;
    private String token;

    // ── Test parameters ───────────────────────────────────────────────────────

    /** Tester class name, e.g. {@code "ItemTester"}. */
    private String tester;

    /** Method name on the tester, e.g. {@code "testSwitch"}. */
    private String method;

    /**
     * Ordered list of method arguments.
     * Each element is a raw JSON value (string, number, boolean, or null)
     * and must be coerced to the correct Java type before reflection.
     */
    private List<Object> params;

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getUrl()         { return url; }
    public void   setUrl(String v) { this.url = v; }

    public String getUsername()         { return username; }
    public void   setUsername(String v) { this.username = v; }

    public String getPassword()         { return password; }
    public void   setPassword(String v) { this.password = v; }

    public String getToken()         { return token; }
    public void   setToken(String v) { this.token = v; }

    public String getTester()         { return tester; }
    public void   setTester(String v) { this.tester = v; }

    public String getMethod()         { return method; }
    public void   setMethod(String v) { this.method = v; }

    public List<Object> getParams()         { return params; }
    public void         setParams(List<Object> v) { this.params = v; }
}
