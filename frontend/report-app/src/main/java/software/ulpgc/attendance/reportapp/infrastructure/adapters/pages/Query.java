package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import io.javalin.http.Context;

import java.net.URLEncoder;
import java.util.Map;
import java.util.TreeMap;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.stream.Collectors.toMap;

public class Query {
    private final String path;
    private final Map<String, String> parameters;

    public Query(String path, Map<String, String> parameters) {
        this.path = path;
        this.parameters = new TreeMap<>(parameters);
    }

    public static Query of(Context context) {
        return new Query(context.path(), context.queryParamMap().entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
                .collect(toMap(Map.Entry::getKey, entry -> entry.getValue().getFirst().strip())));
    }

    public String get(String name) {
        return parameters.getOrDefault(name, "");
    }

    public String get(String name, String fallback) {
        return get(name).isEmpty() ? fallback : get(name);
    }

    public int page() {
        return get("page").matches("\\d{1,6}") ? Integer.parseInt(get("page")) : 1;
    }

    public Query with(String name, String value) {
        Map<String, String> changed = new TreeMap<>(parameters);
        changed.remove("page");
        changed.put(name, value);
        return new Query(path, changed);
    }

    public String linkTo(String name, String value) {
        Map<String, String> changed = new TreeMap<>(parameters);
        changed.put(name, value);
        return new Query(path, changed).toString();
    }

    @Override
    public String toString() {
        return path + parameters.entrySet().stream().filter(entry -> !entry.getValue().isEmpty())
                .map(entry -> entry.getKey() + "=" + URLEncoder.encode(entry.getValue(), UTF_8)).reduce((first, second) -> first + "&" + second)
                .map(query -> "?" + query).orElse("");
    }
}
