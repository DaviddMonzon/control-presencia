package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class HttpScheduleGatewayTest {
    private static final LocalDateTime FROM = LocalDateTime.of(2026, 12, 13, 0, 0);
    private static final LocalDateTime TO = LocalDateTime.of(2026, 12, 16, 0, 0);
    private final Javalin scheduleService =
            Javalin.create(config -> config.routes.get("/v1/schedules/{id}/periods", HttpScheduleGatewayTest::answer)).start(0);
    private final HttpScheduleGateway gateway = new HttpScheduleGateway("http://localhost:" + scheduleService.port());

    private static void answer(Context context) {
        if (context.pathParam("id").equals("s-1") && "2026-12-13T00:00".equals(context.queryParam("from")))
            context.result("[{\"start\":\"2026-12-14T22:00\",\"end\":\"2026-12-15T06:00\",\"label\":\"Night\"}]");
        else if (context.pathParam("id").equals("s-2"))
            context.result("[{\"start\":\"2026-12-14T08:00\",\"end\":\"2026-12-15T08:00\",\"label\":\"Guard\",\"onCall\":true}]");
        else context.status(404).result("{\"error\":\"Schedule not found\"}");
    }

    @AfterEach
    void stopScheduleService() {
        scheduleService.stop();
    }

    @Test
    void readsTheScheduledPeriodsOfThePeriod() {
        assertEquals(Optional.of(List.of(new ScheduledPeriod(LocalDateTime.of(2026, 12, 14, 22, 0), LocalDateTime.of(2026, 12, 15, 6, 0)))),
                gateway.periodsBetween("s-1", FROM, TO));
    }

    @Test
    void unknownScheduleHasNoPeriods() {
        assertEquals(Optional.empty(), gateway.periodsBetween("s-9", FROM, TO));
    }

    @Test
    void unavailableScheduleServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpScheduleGateway("http://localhost:1").periodsBetween("s-1", FROM, TO));
    }

    @Test
    void readsWhichPeriodsAreGuards() {
        assertEquals(Optional.of(List.of(new ScheduledPeriod(LocalDateTime.of(2026, 12, 14, 8, 0), LocalDateTime.of(2026, 12, 15, 8, 0), true))),
                gateway.periodsBetween("s-2", FROM, TO));
    }
}
