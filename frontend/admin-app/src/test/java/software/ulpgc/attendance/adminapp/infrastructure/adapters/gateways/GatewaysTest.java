package software.ulpgc.attendance.adminapp.infrastructure.adapters.gateways;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.Holiday;
import software.ulpgc.attendance.adminapp.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RegisteredSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.adminapp.architecture.model.Shift;
import software.ulpgc.attendance.adminapp.architecture.model.SplitSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.TimeSlot;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GatewaysTest {
    private static final LocalDate DAY = LocalDate.of(2026, 1, 5);
    private final Map<String, String> stored = new HashMap<>();
    private final Javalin service = Javalin.create(config -> {
        config.routes.get("/v1/employees/{code}/assignments/applicable", context -> context.result("{\"department\":\"Oficina\",\"scheduleId\":\"s1\",\"start\":\"2026-01-05\"}"));
        config.routes.get("/v1/schedules/{id}/periods", context -> context.result("[{\"label\":\"Oficina\",\"start\":\"2026-01-05T08:00\",\"end\":\"2026-01-05T15:00\",\"onCall\":false}]"));
        config.routes.get("/v1/schedules/{id}/holidays", context -> context.result("[" + stored.get("holidays of " + context.pathParam("id")) + "]"));
        config.routes.post("/v1/schedules/{id}/holidays", context -> stored.put("holidays of " + context.pathParam("id"), context.body()));
        config.routes.get("/v1/{collection}", context -> context.result("[" + stored.get(context.pathParam("collection")) + "]"));
        config.routes.post("/v1/{collection}", context -> {
            stored.put(context.pathParam("collection"), context.body());
            context.status(201).result("{\"id\":\"s1\"}");
        });
        config.routes.post("/v1/employees/{code}/termination", context -> context.status(409).result("{\"error\":\"Employment already terminated: 0402\"}"));
    }).start(0);
    private final ServiceClient client = new ServiceClient("http://localhost:" + service.port(), Duration.ofSeconds(5));

    @AfterEach
    void stopService() {
        service.stop();
    }

    @Test
    void createdEmployeeIsReadBack() {
        HttpEmployeeGateway gateway = new HttpEmployeeGateway(client);
        gateway.create(FakeBackend.IVAN);
        assertEquals(List.of(FakeBackend.IVAN), gateway.all());
    }

    @Test
    void refusedTerminationIsTranslated() {
        assertEquals(Refusal.EMPLOYEE_ALREADY_LEFT, assertThrows(RefusedException.class, () -> new HttpEmployeeGateway(client).terminate("0402", DAY)).refusal());
    }

    @Test
    void everyTypeOfScheduleIsReadBack() {
        HttpScheduleGateway gateway = new HttpScheduleGateway(client);
        Shift night = new Shift("Noche", new TimeSlot(LocalTime.of(23, 0), Duration.ofHours(8)));
        List<Schedule> schedules = List.of(FakeBackend.OFFICE.schedule(),
                new SplitSchedule("Restaurante", Set.of(DayOfWeek.TUESDAY), FakeBackend.MORNING, new TimeSlot(LocalTime.of(20, 0), Duration.ofHours(4))),
                new RotatingSchedule("Planta", DAY, List.of(Optional.of(night), Optional.empty())), new OnCallSchedule("Urgencias", DAY, 4, FakeBackend.MORNING));
        schedules.forEach(schedule -> {
            gateway.create(schedule);
            assertEquals(List.of(schedule), gateway.all().stream().map(RegisteredSchedule::schedule).toList());
        });
    }

    @Test
    void readsThePeriods() {
        assertEquals(List.of(new ScheduledPeriod("Oficina", DAY.atTime(8, 0), DAY.atTime(15, 0))), new HttpScheduleGateway(client).periodsOf("s1", DAY, DAY.plusDays(1)));
    }

    @Test
    void addedHolidayIsReadBack() {
        HttpScheduleGateway gateway = new HttpScheduleGateway(client);
        gateway.addHoliday("s1", new Holiday(DAY, "Reyes"));
        assertEquals(List.of(new Holiday(DAY, "Reyes")), gateway.holidaysOf("s1"));
    }

    @Test
    void createdAssignmentIsReadBack() {
        HttpAssignmentGateway gateway = new HttpAssignmentGateway(client);
        Assignment assignment = new Assignment(new Assignee.Person("0101"), "s1", DAY, Optional.of(DAY.plusDays(9)));
        gateway.create(assignment);
        assertEquals(List.of(assignment), gateway.all());
        assertEquals(Optional.of(new Assignment(new Assignee.Department("Oficina"), "s1", DAY, Optional.empty())), gateway.applicableTo("0101", DAY));
    }
}
