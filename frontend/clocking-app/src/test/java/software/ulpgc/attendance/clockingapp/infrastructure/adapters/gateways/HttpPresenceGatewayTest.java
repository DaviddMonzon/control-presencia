package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.clockingapp.architecture.ports.BackendException;

import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HttpPresenceGatewayTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private final Javalin service = Javalin.create(config -> config.routes.get("/v1/employees/{code}/presence", HttpPresenceGatewayTest::answer)).start(0);
    private final HttpPresenceGateway gateway = new HttpPresenceGateway(new ServiceClient("http://localhost:" + service.port(), Duration.ofSeconds(5)));

    private static void answer(Context context) {
        switch (context.pathParam("code") + " " + context.queryParam("date")) {
            case "0101 2026-12-21" -> context.result("{\"status\":\"LATE\"}");
            case "0103 2026-12-21" -> context.result(incidentOf("UNSCHEDULED_WORK"));
            case "0104 2026-12-21" -> context.result(incidentOf("EARLY_DEPARTURE"));
            case "0105 2026-12-21" -> context.result(incidentOf("SHORT_REST"));
            case "0106 2026-12-21" -> context.result(incidentOf("OVERTIME"));
            case "bad 2026-12-21" -> context.result("{\"status\":\"UNKNOWN\"}");
            default -> context.status(404).result("{\"error\":\"No schedule assigned\"}");
        }
    }

    private static String incidentOf(String type) {
        return "{\"status\":\"INCIDENT\",\"incidents\":[{\"type\":\"MISSING_EXIT\"},{\"type\":\"" + type + "\"}]}";
    }

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void lastIncidentExplainsTheStatus() {
        assertEquals(PresenceStatus.OUT_OF_SCHEDULE, gateway.statusOf("0103", TODAY));
        assertEquals(PresenceStatus.EARLY_DEPARTURE, gateway.statusOf("0104", TODAY));
        assertEquals(PresenceStatus.INCIDENT, gateway.statusOf("0105", TODAY));
        assertEquals(PresenceStatus.OVERTIME, gateway.statusOf("0106", TODAY));
    }

    @Test
    void readsTheStatus() {
        assertEquals(PresenceStatus.LATE, gateway.statusOf("0101", TODAY));
    }

    @Test
    void employeeWithoutScheduleIsUnassigned() {
        assertEquals(PresenceStatus.UNASSIGNED, gateway.statusOf("0102", TODAY));
    }

    @Test
    void unknownStatusIsReported() {
        assertThrows(BackendException.class, () -> gateway.statusOf("bad", TODAY));
    }
}
