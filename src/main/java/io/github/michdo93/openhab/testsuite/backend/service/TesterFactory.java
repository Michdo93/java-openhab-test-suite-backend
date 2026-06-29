package io.github.michdo93.openhab.testsuite.backend.service;

import io.github.michdo93.openhab.OpenHABClient;
import io.github.michdo93.openhab.testsuite.ChannelTester;
import io.github.michdo93.openhab.testsuite.ItemTester;
import io.github.michdo93.openhab.testsuite.PersistenceTester;
import io.github.michdo93.openhab.testsuite.RuleTester;
import io.github.michdo93.openhab.testsuite.SitemapTester;
import io.github.michdo93.openhab.testsuite.ThingTester;
import io.github.michdo93.openhab.testsuite.backend.model.ConnectRequest;
import io.github.michdo93.openhab.testsuite.backend.model.TestRequest;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Builds {@link OpenHABClient} instances and dispatches test method calls
 * via reflection.
 *
 * <p>All tester classes share the same constructor signature:
 * {@code Tester(OpenHABClient client)} — which makes the dispatch trivial.
 */
@Service
public class TesterFactory {

    // ── Client construction ───────────────────────────────────────────────────

    /**
     * Builds an authenticated {@link OpenHABClient} from the credentials
     * embedded in the request body.
     */
    public OpenHABClient buildClient(String url, String username,
                                     String password, String token) {
        if (url == null || url.isBlank())
            throw new IllegalArgumentException("url is required");
        String base = url.stripTrailing().replaceAll("/+$", "");
        if (token != null && !token.isBlank())
            return new OpenHABClient(base, token);
        return new OpenHABClient(base, username, password);
    }

    public OpenHABClient buildClient(ConnectRequest req) {
        return buildClient(req.getUrl(), req.getUsername(),
                           req.getPassword(), req.getToken());
    }

    public OpenHABClient buildClient(TestRequest req) {
        return buildClient(req.getUrl(), req.getUsername(),
                           req.getPassword(), req.getToken());
    }

    // ── Tester instantiation ──────────────────────────────────────────────────

    /**
     * Returns a new tester instance for the given class name.
     *
     * @param name   tester class name (e.g. {@code "ItemTester"})
     * @param client authenticated client
     * @return tester instance
     * @throws IllegalArgumentException if {@code name} is not a known tester
     */
    public Object buildTester(String name, OpenHABClient client) {
        return switch (name) {
            case "ItemTester"        -> new ItemTester(client);
            case "ThingTester"       -> new ThingTester(client);
            case "RuleTester"        -> new RuleTester(client);
            case "ChannelTester"     -> new ChannelTester(client);
            case "PersistenceTester" -> new PersistenceTester(client);
            case "SitemapTester"     -> new SitemapTester(client);
            default -> throw new IllegalArgumentException(
                    "Unknown tester: '" + name + "'. " +
                    "Valid testers: ItemTester, ThingTester, RuleTester, " +
                    "ChannelTester, PersistenceTester, SitemapTester");
        };
    }

    // ── Method dispatch via reflection ────────────────────────────────────────

    /**
     * Invokes {@code tester.<methodName>(params...)} via reflection.
     *
     * <p>Because the frontend sends all parameters as JSON values
     * (strings, numbers, booleans, nulls), we coerce each element
     * to the declared parameter type of the matching method before invocation.
     *
     * @param tester     tester instance
     * @param methodName method to invoke
     * @param rawParams  raw JSON-deserialized parameters
     * @return return value of the method call
     * @throws Exception on reflection or invocation error
     */
    public Object invoke(Object tester, String methodName,
                         List<Object> rawParams) throws Exception {

        if (rawParams == null) rawParams = List.of();

        // Find the first method whose name matches and has the same arity
        Method target = findMethod(tester.getClass(), methodName, rawParams.size());

        // Coerce each parameter to the declared type
        Object[] args = coerce(rawParams, target.getParameterTypes());

        return target.invoke(tester, args);
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Method findMethod(Class<?> cls, String name, int arity)
            throws NoSuchMethodException {
        for (Method m : cls.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == arity)
                return m;
        }
        // Also try with fewer params if the frontend omits trailing nulls
        for (Method m : cls.getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() >= arity)
                return m;
        }
        throw new NoSuchMethodException(
                cls.getSimpleName() + "." + name + "(" + arity + " params)");
    }

    /**
     * Coerces each raw JSON value to the declared Java parameter type.
     *
     * <p>Handles the common cases:
     * <ul>
     *   <li>{@code String} → passed through</li>
     *   <li>{@code int} / {@code Integer} → {@link Number#intValue()}</li>
     *   <li>{@code boolean} / {@code Boolean} → {@link Boolean}</li>
     *   <li>{@code null} → {@code null}</li>
     * </ul>
     */
    private Object[] coerce(List<Object> raw, Class<?>[] types) {
        Object[] out = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            Object val = (i < raw.size()) ? raw.get(i) : null;
            out[i] = coerceOne(val, types[i]);
        }
        return out;
    }

    private Object coerceOne(Object val, Class<?> target) {
        if (val == null) return null;

        if (target == String.class)
            return val.toString();

        if (target == int.class || target == Integer.class) {
            if (val instanceof Number n) return n.intValue();
            try { return Integer.parseInt(val.toString()); }
            catch (NumberFormatException e) { return 0; }
        }

        if (target == long.class || target == Long.class) {
            if (val instanceof Number n) return n.longValue();
            try { return Long.parseLong(val.toString()); }
            catch (NumberFormatException e) { return 0L; }
        }

        if (target == boolean.class || target == Boolean.class) {
            if (val instanceof Boolean b) return b;
            return Boolean.parseBoolean(val.toString());
        }

        if (target == double.class || target == Double.class) {
            if (val instanceof Number n) return n.doubleValue();
            try { return Double.parseDouble(val.toString()); }
            catch (NumberFormatException e) { return 0.0; }
        }

        // Fallback: pass through and let Java handle it
        return val;
    }
}
