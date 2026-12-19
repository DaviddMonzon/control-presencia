package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import static java.nio.charset.StandardCharsets.UTF_8;

public class ServiceClient {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final String url;
    private final String name;
    private final HttpClient client;

    public ServiceClient(String url, String name) {
        this.url = url;
        this.name = name;
        this.client = HttpClient.newHttpClient();
    }

    public Optional<String> get(String collection, String id) {
        HttpResponse<String> response = send(URI.create(url + "/" + collection + "/" + encoded(id)));
        if (response.statusCode() == 404) return Optional.empty();
        return Optional.of(bodyOf(response));
    }

    public String all(String collection) {
        return bodyOf(send(URI.create(url + "/" + collection)));
    }

    public <T> T read(String body, Function<String, T> parser) {
        try {
            return Objects.requireNonNull(parser.apply(body));
        } catch (RuntimeException e) {
            throw new InvalidResponseException(name, e);
        }
    }

    private String bodyOf(HttpResponse<String> response) {
        if (response.statusCode() != 200) throw unavailable(new IOException(name + " service answered " + response.statusCode()));
        return response.body();
    }

    private UncheckedIOException unavailable(IOException cause) {
        return new UncheckedIOException(name + " service unavailable", cause);
    }

    private HttpResponse<String> send(URI uri) {
        try {
            return client.send(HttpRequest.newBuilder(uri).timeout(TIMEOUT).GET().build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw unavailable(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(new IOException(e));
        }
    }

    private static String encoded(String id) {
        return URLEncoder.encode(id, UTF_8).replace("+", "%20");
    }
}
