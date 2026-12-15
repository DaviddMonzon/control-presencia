package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServiceClientTest {
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/things/{id}", ServiceClientTest::answer);
        config.routes.get("/search", context -> context.result(context.queryParam("from") + "|" + context.queryParam("to")));
    }).start(0);
    private final ServiceClient client = new ServiceClient("http://localhost:" + service.port(), "Thing");

    private static void answer(Context context) {
        switch (context.pathParam("id")) {
            case "known" -> context.result("{\"id\":\"known\"}");
            case "a b?c=d" -> context.result("{\"id\":\"encoded\"}");
            case "broken" -> context.status(500).result("{\"error\":\"Boom\"}");
            default -> context.status(404).result("{\"error\":\"Not found\"}");
        }
    }

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void buildsAPathOfEncodedSegments() {
        assertEquals("/employees/a%20b%3Fc%3Dd/clockings", ServiceClient.path("employees", "a b?c=d", "clockings"));
    }

    @Test
    void returnsTheBodyOfAKnownResource() {
        assertEquals(Optional.of("{\"id\":\"known\"}"), client.get(ServiceClient.path("things", "known")));
    }

    @Test
    void returnsNothingForAnUnknownResource() {
        assertEquals(Optional.empty(), client.get(ServiceClient.path("things", "unknown")));
    }

    @Test
    void encodesTheIdInThePath() {
        assertEquals(Optional.of("{\"id\":\"encoded\"}"), client.get(ServiceClient.path("things", "a b?c=d")));
    }

    @Test
    void sendsTheQueryParameters() {
        assertEquals(Optional.of("2026-12-14T00:00|a b&c"), client.get("/search", Map.of("from", "2026-12-14T00:00", "to", "a b&c")));
    }

    @Test
    void unexpectedAnswerIsReportedAsUnavailable() {
        UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> client.get(ServiceClient.path("things", "broken")));
        assertEquals("Thing service unavailable", exception.getMessage());
    }

    @Test
    void unavailableServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new ServiceClient("http://localhost:1", "Thing").get("/things/known"));
    }

    @Test
    void readsTheBodyWithTheParser() {
        assertEquals("known", client.read("{\"id\":\"known\"}", body -> new Gson().fromJson(body, JsonObject.class).get("id").getAsString()));
    }

    @Test
    void malformedBodyIsReportedAsInvalid() {
        InvalidResponseException exception = assertThrows(InvalidResponseException.class,
                () -> client.read("not json", body -> new Gson().fromJson(body, Object[].class)));
        assertEquals("Thing service answered invalid data", exception.getMessage());
    }

    @Test
    void emptyResultIsReportedAsInvalid() {
        assertThrows(InvalidResponseException.class, () -> client.read("null", body -> null));
    }
}
