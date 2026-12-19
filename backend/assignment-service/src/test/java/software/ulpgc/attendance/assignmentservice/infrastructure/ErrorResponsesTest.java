package software.ulpgc.attendance.assignmentservice.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence.StorageException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorResponsesTest {
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/storage", context -> {
            throw new StorageException("Could not read the database", new SQLException("Connection refused"));
        });
        ErrorResponses.registerIn(config);
    }).start(0);

    @AfterEach
    void stopService() {
        service.stop();
    }

    private HttpResponse<String> get(String path) throws Exception {
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + path)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void storageFailureAnswers503() throws Exception {
        HttpResponse<String> response = get("/storage");
        assertEquals(503, response.statusCode());
        assertEquals("{\"error\":\"Could not read the database\"}", response.body());
    }

    @Test
    void unknownRouteAnswers404AsJson() throws Exception {
        HttpResponse<String> response = get("/v1/unknown");
        assertEquals(404, response.statusCode());
        assertEquals("{\"error\":\"Endpoint GET /v1/unknown not found\"}", response.body());
    }
}
