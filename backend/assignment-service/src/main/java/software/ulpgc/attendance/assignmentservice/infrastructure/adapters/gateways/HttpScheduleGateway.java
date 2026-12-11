package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import software.ulpgc.attendance.assignmentservice.architecture.ports.ScheduleGateway;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class HttpScheduleGateway implements ScheduleGateway {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final String url;
    private final HttpClient client;

    public HttpScheduleGateway(String url) {
        this.url = url;
        this.client = HttpClient.newHttpClient();
    }

    @Override
    public boolean exists(String id) {
        return get("/schedules/" + id).statusCode() == 200;
    }

    private HttpResponse<String> get(String path) {
        try {
            return checked(client.send(HttpRequest.newBuilder(URI.create(url + path)).timeout(TIMEOUT).GET().build(),
                    HttpResponse.BodyHandlers.ofString()));
        } catch (IOException e) {
            throw unavailable(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(new IOException(e));
        }
    }

    private static HttpResponse<String> checked(HttpResponse<String> response) {
        if (response.statusCode() != 200 && response.statusCode() != 404)
            throw unavailable(new IOException("Schedule service answered " + response.statusCode()));
        return response;
    }

    private static UncheckedIOException unavailable(IOException cause) {
        return new UncheckedIOException("Schedule service unavailable", cause);
    }
}
