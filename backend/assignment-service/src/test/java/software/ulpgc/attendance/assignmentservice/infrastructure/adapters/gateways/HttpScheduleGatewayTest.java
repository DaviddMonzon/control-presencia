package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpScheduleGatewayTest {
    private final Javalin scheduleService = Javalin.create(config -> config.routes.get("/v1/schedules/{id}", context -> {
        if (context.pathParam("id").equals("office")) context.result("{\"id\":\"office\"}");
        else context.status(404).result("{\"error\":\"Schedule not found\"}");
    })).start(0);
    private final HttpScheduleGateway gateway = new HttpScheduleGateway("http://localhost:" + scheduleService.port());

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
}
