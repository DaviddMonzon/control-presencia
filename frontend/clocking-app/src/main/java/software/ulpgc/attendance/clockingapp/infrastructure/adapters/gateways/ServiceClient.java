package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.attendance.clockingapp.architecture.ports.BackendException;
import software.ulpgc.attendance.clockingapp.architecture.ports.UnreachableBackendException;

import java.io.IOException;
import java.net.ConnectException;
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
    private final String url;
    private final Duration timeout;
    private final HttpClient client;

    public ServiceClient(String url, Duration timeout) {
        this.url = url;
        this.timeout = timeout;
        this.client = HttpClient.newHttpClient();
    }

    public static String path(String... segments) {
        return Arrays.stream(segments).map(ServiceClient::encoded).collect(joining("/", "/", ""));
    }

    public Optional<String> get(String path, Map<String, String> query) {
        HttpResponse<String> response = send(request(path + queryOf(query)).GET());
        return response.statusCode() == 404 ? Optional.empty() : Optional.of(bodyOf(response));
    }

    public String post(String path, String body, Map<String, String> headers) {
        HttpRequest.Builder request = request(path).POST(HttpRequest.BodyPublishers.ofString(body));
        headers.forEach(request::header);
        return bodyOf(send(request));
    }

    public void delete(String path) {
        bodyOf(send(request(path).DELETE()));
    }

    public <T> T read(String body, Function<String, T> parser) {
        try {
            return Objects.requireNonNull(parser.apply(body));
        } catch (RuntimeException e) {
            throw new BackendException(url + " answered invalid data", e);
        }
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(url + path)).timeout(timeout);
    }

    private String bodyOf(HttpResponse<String> response) {
        if (response.statusCode() / 100 == 2) return response.body();
        if (response.statusCode() / 100 == 4) throw new RequestRejectedException(errorOf(response));
        throw new BackendException(url + " answered " + response.statusCode() + ": " + response.body(), null);
    }

    private String errorOf(HttpResponse<String> response) {
        return read(response.body(), body -> new Gson().fromJson(body, JsonObject.class).get("error").getAsString());
    }

    private HttpResponse<String> send(HttpRequest.Builder request) {
        try {
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (ConnectException e) {
            throw new UnreachableBackendException(url + " is unreachable", e);
        } catch (IOException e) {
            throw new BackendException(url + " did not answer", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BackendException(url + " was interrupted", e);
        }
    }

    private static String queryOf(Map<String, String> query) {
        return new TreeMap<>(query).entrySet().stream().map(entry -> encoded(entry.getKey()) + "=" + encoded(entry.getValue()))
                .collect(joining("&", query.isEmpty() ? "" : "?", ""));
    }

    private static String encoded(String value) {
        return URLEncoder.encode(value, UTF_8).replace("+", "%20");
    }
}
