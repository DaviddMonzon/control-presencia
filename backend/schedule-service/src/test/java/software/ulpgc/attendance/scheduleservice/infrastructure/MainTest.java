package software.ulpgc.attendance.scheduleservice.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryHolidayStore;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.persistence.InMemoryScheduleStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    private static final String OFFICE = "{\"type\":\"continuous\",\"name\":\"Office\",\"days\":[\"MONDAY\"],\"slot\":{\"start\":\"08:00\",\"length\":\"PT7H\"}}";
    private final InMemoryScheduleStore store = new InMemoryScheduleStore() {
        @Override
        public Optional<Schedule> load(String id) {
            if (id.equals("boom")) throw new RuntimeException("Broken store");
            return super.load(id);
        }
    };
    private final Javalin service = Javalin.create(config -> Main.init(config, store, new InMemoryHolidayStore())).start(0);
    private final HttpClient client = HttpClient.newHttpClient();

    @AfterEach
    void stopService() {
        service.stop();
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + service.port() + path))
                .method(method, HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET", path, "");
    }

    private static void assertError(int status, String message, HttpResponse<String> response) {
        assertEquals(status, response.statusCode());
        assertEquals("{\"error\":\"" + message + "\"}", response.body());
    }

    @Test
    void createdScheduleAnswers201() throws Exception {
        assertEquals(201, send("POST", "/v1/schedules", OFFICE).statusCode());
    }

    @Test
    void repeatedNameAnswers409() throws Exception {
        send("POST", "/v1/schedules", OFFICE);
        assertError(409, "Schedule already exists: Office", send("POST", "/v1/schedules", OFFICE));
    }

    @Test
    void holidayLeavesTheDayWithoutPeriods() throws Exception {
        String schedule = "/v1/schedules/" + send("POST", "/v1/schedules", OFFICE).body().split("\"")[3];
        String localHoliday = "{\"date\":\"2026-12-28\",\"name\":\"Local holiday\"}";
        assertEquals(201, send("POST", schedule + "/holidays", localHoliday).statusCode());
        assertEquals("[" + localHoliday + "]", get(schedule + "/holidays").body());
        assertEquals("[]", get(schedule + "/periods?from=2026-12-28T00:00&to=2026-12-29T00:00").body());
        assertError(409, "Holiday already exists: 2026-12-28", send("POST", schedule + "/holidays", localHoliday));
        assertError(400, "Missing name", send("POST", schedule + "/holidays", "{\"date\":\"2026-12-29\"}"));
        assertError(400, "Missing holiday", send("POST", schedule + "/holidays", ""));
        assertError(404, "Schedule not found: office", send("POST", "/v1/schedules/office/holidays", localHoliday));
    }

    @Test
    void invalidDataAnswers400() throws Exception {
        assertError(400, "Invalid JSON", send("POST", "/v1/schedules", "{"));
        assertError(400, "Missing type", send("POST", "/v1/schedules", "{}"));
        assertError(400, "Invalid date or time", get("/v1/schedules/office/periods?from=tomorrow&to=2026-12-15T00:00"));
    }

    @Test
    void unknownScheduleAnswers404() throws Exception {
        assertError(404, "Schedule not found: office", get("/v1/schedules/office"));
    }

    @Test
    void unexpectedErrorAnswers500() throws Exception {
        assertError(500, "Internal server error", get("/v1/schedules/boom"));
    }

    @Test
    void unknownRouteAnswers404AsJson() throws Exception {
        assertError(404, "Endpoint GET /v1/unknown not found", get("/v1/unknown"));
    }

    @Test
    void healthAnswersOk() throws Exception {
        HttpResponse<String> response = get("/health");
        assertEquals(200, response.statusCode());
        assertEquals("OK", response.body());
    }
}
