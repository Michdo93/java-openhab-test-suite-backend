# java-openhab-test-suite-backend

Stateless Spring Boot backend for the
[java-openhab-test-suite](https://github.com/Michdo93/java-openhab-test-suite)
web frontend.

Every request carries credentials in the body — no session state is stored.
The backend instantiates the requested tester class per call, invokes the
method via reflection, captures `System.out`/`System.err`, and returns the
result as JSON.

## Dependencies

| Dependency | Source |
|---|---|
| `java-openhab-rest-client` 1.0.1 | JitPack |
| `java-openhab-test-suite` 1.0.0 | JitPack |
| Spring Boot 3.2.5 | Maven Central |
| org.json 20240303 | Maven Central |

## Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/` | Health check / wake-up |
| `POST` | `/api/connect` | Verify credentials |
| `POST` | `/api/test` | Run a tester method |

### `POST /api/connect`

```json
{ "url": "https://myopenhab.org", "username": "user@example.com", "password": "secret" }
```

Response:

```json
{ "loggedIn": true, "isCloud": true }
```

### `POST /api/test`

```json
{
  "url":      "https://myopenhab.org",
  "username": "user@example.com",
  "password": "secret",
  "tester":   "ItemTester",
  "method":   "testSwitch",
  "params":   ["MySwitch", "ON", "ON", 10]
}
```

Response:

```json
{ "result": true, "output": "OK: MySwitch reached state ON" }
```

Available testers: `ItemTester`, `ThingTester`, `RuleTester`,
`ChannelTester`, `PersistenceTester`, `SitemapTester`.

## Local development

```bash
mvn spring-boot:run
# → http://localhost:8080
```

## Docker

```bash
docker build -t java-openhab-test-suite-backend .
docker run -p 8080:8080 java-openhab-test-suite-backend
```

## Deploy on Render.com

### Prerequisites

Both JitPack dependencies must be available before deploying:

1. Push `java-openhab-rest-client` to GitHub and create tag `v1.0.1`
   → `https://jitpack.io/#Michdo93/java-openhab-rest-client/1.0.1`
2. Push `java-openhab-test-suite` to GitHub and create tag `v1.0.0`
   → `https://jitpack.io/#Michdo93/java-openhab-test-suite/1.0.0`

JitPack builds on first request — visit the JitPack URLs above to trigger
the build and confirm the green status badge before deploying the backend.

### Deploy steps

1. Push this repository to GitHub.
2. On [render.com](https://render.com): **New → Web Service → Connect repository**.
3. Settings:
   - **Language:** Docker
   - **Region:** Frankfurt (EU Central)
   - **Plan:** Free
   - **Environment variable:** `PORT = 8080`
4. Click **Deploy**.

The live URL will be:
`https://java-openhab-test-suite-backend.onrender.com`

## Important: SSE timeout

`ItemTester.testSwitch()` and similar methods open an internal SSE
connection and block for up to `timeout` seconds waiting for the state
change event. The Render.com Free Tier kills HTTP requests after ~30
seconds, so the frontend caps the timeout input at 20 seconds.

## License

MIT License
