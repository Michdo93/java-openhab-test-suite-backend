package io.github.michdo93.openhab.testsuite.backend.model;

/** Credentials sent to {@code POST /api/connect}. */
public class ConnectRequest {

    private String url;
    private String username;
    private String password;
    private String token;

    public String getUrl()         { return url; }
    public void   setUrl(String v) { this.url = v; }

    public String getUsername()         { return username; }
    public void   setUsername(String v) { this.username = v; }

    public String getPassword()         { return password; }
    public void   setPassword(String v) { this.password = v; }

    public String getToken()         { return token; }
    public void   setToken(String v) { this.token = v; }
}
