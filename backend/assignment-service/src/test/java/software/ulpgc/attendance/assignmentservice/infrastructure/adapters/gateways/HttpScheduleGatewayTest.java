package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.*;

class HttpScheduleGatewayTest {
    private final Javalin scheduleService =
            Javalin.create(config -> config.routes.get("/schedules/{id}", HttpScheduleGatewayTest::answer)).start(0);
    private final HttpScheduleGateway gateway = new HttpScheduleGateway("http://localhost:" + scheduleService.port());

    private static void answer(Context context) {
        switch (context.pathParam("id")) {
            case "office" -> context.result("{\"id\":\"office\",\"type\":\"continuous\"}");
            case "broken" -> context.status(500).result("{\"error\":\"Boom\"}");
            default -> context.status(404).result("{\"error\":\"Schedule not found\"}");
        }
    }

    @AfterEach
    void stopScheduleService() {
        scheduleService.stop();
    }

    @Test
    void knownScheduleExists() {
        assertTrue(gateway.exists("office"));
    }

    @Test
    void unknownScheduleDoesNotExist() {
        assertFalse(gateway.exists("unknown"));
    }

    @Test
    void unexpectedAnswerIsReportedAsUnavailable() {
        assertThrows(UncheckedIOException.class, () -> gateway.exists("broken"));
    }

    @Test
    void unavailableScheduleServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpScheduleGateway("http://localhost:1").exists("office"));
    }
}
