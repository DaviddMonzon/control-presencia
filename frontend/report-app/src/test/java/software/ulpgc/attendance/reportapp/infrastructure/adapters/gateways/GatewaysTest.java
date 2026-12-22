package software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.reportapp.architecture.model.Alert;
import software.ulpgc.attendance.reportapp.architecture.model.Clocking;
import software.ulpgc.attendance.reportapp.architecture.model.ClockingChain;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;
import software.ulpgc.attendance.reportapp.architecture.model.Period;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceReport;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;
import software.ulpgc.attendance.reportapp.architecture.ports.BackendException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GatewaysTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 18);
    private static final String PRESENCE = "{\"date\":\"2026-12-18\",\"status\":\"LATE\",\"scheduled\":\"PT7H\",\"worked\":\"PT6H46M\",\"overtime\":\"PT0S\","
            + "\"deviation\":\"PT-14M\",\"incidents\":[{\"type\":\"LATE_ARRIVAL\",\"time\":\"2026-12-18T08:14\"}]}";
    private static final Incident LATE_ARRIVAL = new Incident(IncidentType.LATE_ARRIVAL, DAY.atTime(8, 14));
    private static final Presence LATE = new Presence(DAY, PresenceStatus.LATE, Duration.ofHours(7), Duration.ofMinutes(406), Duration.ofMinutes(-14), List.of(LATE_ARRIVAL));
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/v1/employees", context -> context.result("[{\"code\":\"0101\",\"firstName\":\"Ana\",\"lastName\":\"Suárez\",\"department\":\"Oficina\",\"hiredOn\":\"2025-02-03\"}]"));
        config.routes.get("/v1/presence", context -> context.result("{\"0101\":" + PRESENCE + "}"));
        config.routes.get("/v1/employees/0101/report", context -> context.result("{\"scheduled\":\"PT7H\",\"worked\":\"PT6H46M\",\"overtime\":\"PT0S\",\"deviation\":\"PT-14M\",\"days\":[" + PRESENCE + "]}"));
        config.routes.get("/v1/incidents", context -> context.result("{\"0101\":[{\"type\":\"LATE_ARRIVAL\",\"time\":\"2026-12-18T08:14\"}]}"));
        config.routes.get("/v1/alerts", context -> context.result("[{\"id\":\"a\",\"employee\":\"0101\",\"type\":\"LATE_ARRIVAL\",\"time\":\"2026-12-18T08:14\"}]"));
        config.routes.delete("/v1/alerts/{id}", context -> context.status(404).result("{\"error\":\"Alert not found: a\"}"));
        config.routes.get("/v1/employees/0101/clockings", context -> context.result("[{\"time\":\"2026-12-18T08:14\",\"type\":\"IN\",\"origin\":\"TERMINAL\"}]"));
        config.routes.get("/v1/employees/0101/clockings/chain", context -> context.result("{\"clockings\":2,\"intact\":false,\"head\":\"ab\",\"brokenAt\":\"id1\"}"));
        config.routes.get("/v1/employees/0101/clockings/months/2026-12", context -> context.result("id,employee\r\n"));
        config.routes.get("/v1/employees/0101/assignments/applicable", context -> context.result("{\"scheduleId\":\"s1\"}"));
        config.routes.get("/v1/schedules", context -> context.result("[{\"id\":\"s1\",\"name\":\"Oficina\"}]"));
    }).start(0);
    private final ServiceClient client = new ServiceClient("http://localhost:" + service.port(), Duration.ofSeconds(5));

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void readsTheEmployees() {
        assertEquals(List.of(new Employee("0101", "Ana", "Suárez", "Oficina", LocalDate.of(2025, 2, 3), Optional.empty())), new HttpEmployeeGateway(client).all());
        assertEquals(Optional.empty(), new HttpEmployeeGateway(client).find("0499"));
    }

    @Test
    void readsPresencesReportsAndIncidents() {
        HttpPresenceGateway gateway = new HttpPresenceGateway(client);
        Period period = new Period(DAY, DAY);
        assertEquals(Map.of("0101", LATE), gateway.on(DAY));
        assertEquals(new PresenceReport(Duration.ofHours(7), Duration.ofMinutes(406), Duration.ZERO, Duration.ofMinutes(-14), List.of(LATE)), gateway.reportOf("0101", period));
        assertEquals(Map.of("0101", List.of(LATE_ARRIVAL)), gateway.incidentsIn(period));
    }

    @Test
    void readsTheAlertsAndIgnoresTheOnesAlreadyDismissed() {
        HttpAlertGateway gateway = new HttpAlertGateway(client);
        assertEquals(List.of(new Alert("a", "0101", LATE_ARRIVAL)), gateway.all());
        assertDoesNotThrow(() -> gateway.dismiss("a"));
    }

    @Test
    void readsClockingsChainAndCsv() {
        HttpClockingGateway gateway = new HttpClockingGateway(client);
        assertEquals(List.of(new Clocking(DAY.atTime(8, 14), true, "TERMINAL")), gateway.clockingsBetween("0101", DAY, DAY.plusDays(1)));
        assertEquals(new ClockingChain(2, false, "ab", Optional.of("id1")), gateway.chainOf("0101"));
        assertEquals("id,employee\r\n", gateway.csvOf("0101", YearMonth.of(2026, 12)));
        assertThrows(BackendException.class, () -> gateway.chainOf("0499"));
    }

    @Test
    void readsTheNameOfTheScheduleOfEachEmployee() {
        assertEquals(Map.of("0101", "Oficina", "0102", ""), new HttpScheduleGateway(client, client).namesOf(List.of("0101", "0102"), DAY));
    }
}
