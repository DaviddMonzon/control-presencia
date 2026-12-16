package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HttpAssignmentGatewayTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);
    private final Javalin assignmentService =
            Javalin.create(config -> config.routes.get("/v1/employees/{code}/assignments/applicable", HttpAssignmentGatewayTest::answer)).start(0);
    private final HttpAssignmentGateway gateway = new HttpAssignmentGateway("http://localhost:" + assignmentService.port());

    private static void answer(Context context) {
        if (context.pathParam("code").equals("E-001") && "2026-12-14".equals(context.queryParam("date")))
            context.result("{\"id\":\"a-1\",\"employee\":\"E-001\",\"scheduleId\":\"s-1\",\"start\":\"2026-01-01\"}");
        else context.status(404).result("{\"error\":\"No schedule assigned\"}");
    }

    @AfterEach
    void stopAssignmentService() {
        assignmentService.stop();
    }

    @Test
    void readsTheScheduleOfTheApplicableAssignment() {
        assertEquals(Optional.of("s-1"), gateway.scheduleOf("E-001", DAY));
    }

    @Test
    void noApplicableAssignmentMeansNoSchedule() {
        assertEquals(Optional.empty(), gateway.scheduleOf("E-001", DAY.plusDays(1)));
        assertEquals(Optional.empty(), gateway.scheduleOf("E-002", DAY));
    }

    @Test
    void unavailableAssignmentServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpAssignmentGateway("http://localhost:1").scheduleOf("E-001", DAY));
    }
}
