package software.ulpgc.attendance.clockingapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.ports.BackendException;
import software.ulpgc.attendance.clockingapp.architecture.usecases.ClockingAlreadyRegisteredException;
import software.ulpgc.attendance.clockingapp.architecture.usecases.ClockingNotAllowedException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static software.ulpgc.attendance.clockingapp.architecture.model.ClockingType.IN;

class HttpClockingGatewayTest {
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 21, 8, 0);
    private final List<String> received = new ArrayList<>();
    private String rejection = "";
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/v1/employees/{code}/clockings", context -> context.result("[{\"id\":\"1\",\"employee\":\"0101\",\"time\":\"2026-12-21T08:00\",\"type\":\"IN\",\"origin\":\"TERMINAL\"}]"));
        config.routes.post("/v1/clockings", this::register);
    }).start(0);
    private final HttpClockingGateway gateway = new HttpClockingGateway(new ServiceClient("http://localhost:" + service.port(), Duration.ofSeconds(5)), "secret");

    private void register(Context context) {
        received.add(context.header("Terminal-Key") + " " + context.body());
        if (rejection.isEmpty()) context.status(201).result("{\"id\":\"1\"}");
        else context.status(409).result("{\"error\":\"" + rejection + "\"}");
    }

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void readsTheClockings() {
        assertEquals(List.of(new Clocking(EIGHT, IN)), gateway.clockingsBetween("0101", EIGHT, EIGHT.plusHours(1)));
    }

    @Test
    void registersAsATerminalWithItsKey() {
        gateway.register("0101", new Clocking(EIGHT, IN));
        assertEquals(List.of("secret {\"employee\":\"0101\",\"time\":\"2026-12-21T08:00\",\"type\":\"IN\",\"origin\":\"TERMINAL\"}"), received);
    }

    @Test
    void incoherentClockingWasAlreadyRegistered() {
        rejection = "Incoherent clocking: IN of 0101 at 2026-12-21T08:00";
        assertThrows(ClockingAlreadyRegisteredException.class, () -> gateway.register("0101", new Clocking(EIGHT, IN)));
    }

    @Test
    void inactiveEmployeeCannotClock() {
        rejection = "Employee not active on 2026-12-21: 0101";
        assertThrows(ClockingNotAllowedException.class, () -> gateway.register("0101", new Clocking(EIGHT, IN)));
    }

    @Test
    void anyOtherRejectionIsAFailure() {
        rejection = "Missing or invalid terminal key";
        assertThrows(BackendException.class, () -> gateway.register("0101", new Clocking(EIGHT, IN)));
    }
}
