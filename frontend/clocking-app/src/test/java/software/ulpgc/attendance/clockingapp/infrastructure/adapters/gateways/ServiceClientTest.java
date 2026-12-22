package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.ports.BackendException;
import software.ulpgc.attendance.clockingapp.architecture.ports.UnreachableBackendException;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceClientTest {
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/things/{id}", ServiceClientTest::answer);
        config.routes.get("/search", context -> context.result(context.queryParam("from") + "|" + context.queryParam("to")));
        config.routes.post("/things", context -> context.status(201).result(context.header("Key") + context.body()));
        config.routes.post("/rejected", context -> context.status(409).result("{\"error\":\"Thing already exists: a\"}"));
        config.routes.delete("/things/{id}", context -> context.status(204));
    }).start(0);
    private final ServiceClient client = clientOf("http://localhost:" + service.port());

    private static ServiceClient clientOf(String url) {
        return new ServiceClient(url, Duration.ofSeconds(5));
    }

    private static void answer(Context context) {
        switch (context.pathParam("id")) {
            case "a b?c=d" -> context.result("encoded");
            case "broken" -> context.status(503).result("{\"error\":\"Boom\"}");
            default -> context.status(404).result("{\"error\":\"Not found\"}");
        }
    }

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void encodesTheSegmentsOfThePath() {
        assertEquals(Optional.of("encoded"), client.get(ServiceClient.path("things", "a b?c=d"), Map.of()));
    }

    @Test
    void sendsTheQueryParameters() {
        assertEquals(Optional.of("2026-12-14T00:00|a b&c"), client.get("/search", Map.of("from", "2026-12-14T00:00", "to", "a b&c")));
    }

    @Test
    void unknownResourceIsEmpty() {
        assertEquals(Optional.empty(), client.get("/things/unknown", Map.of()));
    }

    @Test
    void postsTheBodyAndTheHeaders() {
        assertEquals("secret{}", client.post("/things", "{}", Map.of("Key", "secret")));
    }

    @Test
    void deletesAResource() {
        assertDoesNotThrow(() -> client.delete("/things/a"));
    }

    @Test
    void rejectionCarriesTheErrorOfTheBackend() {
        RequestRejectedException exception = assertThrows(RequestRejectedException.class, () -> client.post("/rejected", "{}", Map.of()));
        assertEquals("Thing already exists: a", exception.getMessage());
        assertTrue(exception.isAbout("Thing already exists"));
    }

    @Test
    void backendFailureIsReported() {
        assertThrows(BackendException.class, () -> client.get("/things/broken", Map.of()));
    }

    @Test
    void unreachableBackendIsReported() {
        assertThrows(UnreachableBackendException.class, () -> clientOf("http://localhost:1").get("/things/a", Map.of()));
    }

    @Test
    void malformedBodyIsReported() {
        assertThrows(BackendException.class, () -> client.read("not json", body -> new Gson().fromJson(body, Object[].class)));
    }
}
