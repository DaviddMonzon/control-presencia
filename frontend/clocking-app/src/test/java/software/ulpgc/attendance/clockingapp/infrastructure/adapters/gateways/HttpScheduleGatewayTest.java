package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HttpScheduleGatewayTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private static final String PERIODS = "[{\"label\":\"Noche\",\"start\":\"2026-12-20T23:00\",\"end\":\"2026-12-21T07:00\",\"onCall\":false},"
            + "{\"label\":\"Noche\",\"start\":\"2026-12-21T23:00\",\"end\":\"2026-12-22T07:00\",\"onCall\":false}]";
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/v1/employees/0101/assignments/applicable", context -> context.result("{\"scheduleId\":\"s1\"}"));
        config.routes.get("/v1/schedules/s1/periods", context -> context.result(PERIODS));
    }).start(0);
    private final ServiceClient client = new ServiceClient("http://localhost:" + service.port(), Duration.ofSeconds(5));
    private final HttpScheduleGateway gateway = new HttpScheduleGateway(client, client);

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void readsThePeriodsThatStartEachDay() {
        assertEquals(List.of(new ScheduledPeriod(TODAY.atTime(23, 0), TODAY.plusDays(1).atTime(7, 0))), gateway.periodsOf("0101", TODAY, TODAY.plusDays(1)));
        assertEquals(2, gateway.periodsOf("0101", TODAY.minusDays(1), TODAY.plusDays(1)).size());
    }

    @Test
    void employeeWithoutAssignmentHasNoPeriods() {
        assertEquals(List.of(), gateway.periodsOf("0102", TODAY, TODAY.plusDays(1)));
    }
}
