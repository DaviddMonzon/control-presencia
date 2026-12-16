package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TerminalEndPointTest {
    private final Javalin service = Javalin.create(config -> {
        config.routes.post("/terminal", new TerminalEndPoint("secret", context -> context.result("done")));
        config.routes.exception(InvalidTerminalKeyException.class, (exception, context) -> context.status(401));
    }).start(0);

    @AfterEach
    void stopService() {
        service.stop();
    }

    private HttpRequest.Builder request() {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + "/terminal")).POST(HttpRequest.BodyPublishers.noBody());
    }

    private static int statusWith(HttpRequest.Builder request) throws Exception {
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
    }

    @Test
    void requestWithTheKeyReachesTheEndPoint() throws Exception {
        assertEquals(200, statusWith(request().header(TerminalEndPoint.HEADER, "secret")));
    }

    @Test
    void requestWithAWrongKeyIsRejected() throws Exception {
        assertEquals(401, statusWith(request().header(TerminalEndPoint.HEADER, "guess")));
    }

    @Test
    void requestWithoutKeyIsRejected() throws Exception {
        assertEquals(401, statusWith(request()));
    }
}
