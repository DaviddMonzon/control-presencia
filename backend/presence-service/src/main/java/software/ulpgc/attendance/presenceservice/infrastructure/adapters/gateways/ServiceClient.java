package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.stream.Collectors.joining;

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

    public static String path(String... segments) {
        return Arrays.stream(segments).map(ServiceClient::encoded).collect(joining("/", "/", ""));
    }

    public Optional<String> get(String path) {
        return get(path, Map.of());
    }

    public Optional<String> get(String path, Map<String, String> query) {
        HttpResponse<String> response = send(URI.create(url + path + queryOf(query)));
        if (response.statusCode() == 404) return Optional.empty();
        if (response.statusCode() != 200) throw unavailable(new IOException(name + " service answered " + response.statusCode()));
        return Optional.of(response.body());
    }

    private static String queryOf(Map<String, String> query) {
        return new TreeMap<>(query).entrySet().stream().map(entry -> encoded(entry.getKey()) + "=" + encoded(entry.getValue()))
                .collect(joining("&", query.isEmpty() ? "" : "?", ""));
    }

    public <T> T read(String body, Function<String, T> parser) {
        try {
            return Objects.requireNonNull(parser.apply(body));
        } catch (RuntimeException e) {
            throw new InvalidResponseException(name, e);
        }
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

    private static String encoded(String value) {
        return URLEncoder.encode(value, UTF_8).replace("+", "%20");
    }
}
