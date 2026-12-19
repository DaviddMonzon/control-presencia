package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServiceClientTest {
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/things", context -> context.result("[{\"id\":\"known\"}]"));
        config.routes.get("/broken-things", context -> context.status(500));
        config.routes.get("/things/{id}", ServiceClientTest::answer);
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
    void returnsTheBodyOfAKnownResource() {
        assertEquals(Optional.of("{\"id\":\"known\"}"), client.get("things", "known"));
    }

    @Test
    void returnsNothingForAnUnknownResource() {
        assertEquals(Optional.empty(), client.get("things", "unknown"));
    }

    @Test
    void encodesTheIdInThePath() {
        assertEquals(Optional.of("{\"id\":\"encoded\"}"), client.get("things", "a b?c=d"));
    }

    @Test
    void unexpectedAnswerIsReportedAsUnavailable() {
        UncheckedIOException exception = assertThrows(UncheckedIOException.class, () -> client.get("things", "broken"));
        assertEquals("Thing service unavailable", exception.getMessage());
    }

    @Test
    void unavailableServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new ServiceClient("http://localhost:1", "Thing").get("things", "known"));
    }

    @Test
    void returnsTheBodyOfAWholeCollection() {
        assertEquals("[{\"id\":\"known\"}]", client.all("things"));
    }

    @Test
    void unexpectedAnswerForACollectionIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> client.all("broken-things"));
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
