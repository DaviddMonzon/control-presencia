package software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;
import software.ulpgc.attendance.presenceservice.architecture.model.ClockingType;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HttpClockingGatewayTest {
    private static final LocalDateTime FROM = LocalDateTime.of(2026, 12, 13, 0, 0);
    private static final LocalDateTime TO = LocalDateTime.of(2026, 12, 16, 0, 0);
    private final Javalin clockingService =
            Javalin.create(config -> config.routes.get("/v1/employees/{code}/clockings", HttpClockingGatewayTest::answer)).start(0);
    private final HttpClockingGateway gateway = new HttpClockingGateway("http://localhost:" + clockingService.port());

    private static void answer(Context context) {
        if (context.pathParam("code").equals("E-001") && "2026-12-16T00:00".equals(context.queryParam("to")))
            context.result("[{\"id\":\"c-1\",\"employee\":\"E-001\",\"time\":\"2026-12-14T08:02:30\",\"type\":\"IN\",\"origin\":\"TERMINAL\"}]");
        else context.result("[]");
    }

    @AfterEach
    void stopClockingService() {
        clockingService.stop();
    }

    @Test
    void readsTheTimeAndTypeOfEachClocking() {
        assertEquals(List.of(new Clocking(LocalDateTime.of(2026, 12, 14, 8, 2, 30), ClockingType.IN)),
                gateway.clockingsBetween("E-001", FROM, TO));
    }

    @Test
    void employeeWithoutClockingsHasNone() {
        assertEquals(List.of(), gateway.clockingsBetween("E-002", FROM, TO));
    }

    @Test
    void unavailableClockingServiceIsReported() {
        assertThrows(UncheckedIOException.class, () -> new HttpClockingGateway("http://localhost:1").clockingsBetween("E-001", FROM, TO));
    }
}
