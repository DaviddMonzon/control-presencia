package software.ulpgc.attendance.adminapp.infrastructure;

import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.usecases.FakeBackend;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-21T19:45:00Z"), ZoneId.of("UTC"));
    private final FakeBackend backend = new FakeBackend();
    private final Javalin app = Javalin.create(config -> Main.init(config, backend.employeeGateway(), backend.scheduleGateway(), backend.assignmentGateway(), CLOCK)).start(0);
    private final HttpClient client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    @AfterEach
    void stopApp() {
        app.stop();
    }

    private HttpRequest.Builder to(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + app.port() + path));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(to(path).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String form) throws Exception {
        return client.send(to(path).header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(form)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private static void assertShows(int status, String text, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(), response.body());
        assertTrue(response.body().contains(text), response.body());
    }

    @Test
    void weekShowsTheSchedules() throws Exception {
        backend.periods.add(new ScheduledPeriod("Oficina", TODAY.atTime(8, 0), TODAY.atTime(15, 0)));
        assertShows(200, "08–15 h", get("/"));
        assertShows(200, "Lunes a viernes, un tramo", get("/schedules"));
    }

    @Test
    void scheduleShowsItsPeriods() throws Exception {
        assertShows(200, "Oficina <span>continuo</span>", get("/schedules/s1"));
        assertShows(200, "Como máximo 31 días.", get("/schedules/s1?from=2026-01-01&to=2026-12-31"));
        assertShows(404, "Ese horario ya no existe.", get("/schedules/s9"));
    }

    @Test
    void addsAHolidayAndShowsItsWeek() throws Exception {
        assertShows(200, "Festivo · Navidad", post("/schedules/s1/holidays", "date=2026-12-25&name=Navidad"));
        assertShows(200, "25/12/2026", get("/schedules/s1"));
    }

    @Test
    void wrongHolidayIsExplained() throws Exception {
        assertShows(200, "<details class=\"action\"><summary>", get("/schedules/s1"));
        assertShows(400, "Falta el nombre.", post("/schedules/s1/holidays", "date=2026-12-25&name="));
        assertShows(400, "<details class=\"action\" open>", post("/schedules/s1/holidays", "date=2026-12-25&name="));
        backend.refusal = Optional.of(Refusal.HOLIDAY_REPEATED);
        assertShows(400, "Ese día ya es festivo en este horario.", post("/schedules/s1/holidays", "date=2026-12-25&name=Navidad"));
    }

    @Test
    void assigningFromAScheduleHasItChosen() throws Exception {
        assertShows(200, "href=\"/assignments?schedule=s1\"", get("/schedules/s1"));
        assertShows(200, "<option value=\"s1\" selected>", get("/assignments?schedule=s1"));
        assertShows(200, "<option value=\"s1\">", get("/assignments"));
    }

    @Test
    void createsASchedule() throws Exception {
        assertShows(200, "Horario «Tienda» creado.", post("/schedules", "action=create&type=CONTINUOUS&name=Tienda&day=MONDAY&start=09:00&length=8"));
        assertEquals(2, backend.schedules.size());
    }

    @Test
    void wrongScheduleKeepsWhatWasWritten() throws Exception {
        HttpResponse<String> response = post("/schedules", "action=create&type=CONTINUOUS&name=Tienda&start=09:00&length=8");
        assertShows(400, "Marca al menos un día.", response);
        assertShows(400, "value=\"Tienda\"", response);
    }

    @Test
    void repeatedScheduleNameIsExplained() throws Exception {
        backend.refusal = Optional.of(Refusal.SCHEDULE_NAME_TAKEN);
        assertShows(400, "Ya hay un horario que se llama «Oficina».", post("/schedules", "type=CONTINUOUS&name=Oficina&day=MONDAY&start=09:00&length=8"));
    }

    @Test
    void changingTheTypeKeepsTheNameWithoutCreating() throws Exception {
        assertShows(200, "Segundo tramo", post("/schedules", "action=SPLIT&type=CONTINUOUS&name=Tienda"));
        assertShows(200, "Día 1", post("/schedules", "action=add-shift&type=ROTATING&name=Tienda"));
        assertEquals(1, backend.schedules.size());
    }

    @Test
    void assignsASchedule() throws Exception {
        assertShows(200, "Horario asignado a Departamento Oficina.", post("/assignments", "target=department&department=Oficina&schedule=s1&start=2026-12-21"));
        assertEquals(List.of(new Assignment(new Assignee.Department("Oficina"), "s1", TODAY, Optional.empty())), backend.assignments);
    }

    @Test
    void refusedAssignmentIsExplained() throws Exception {
        backend.refusal = Optional.of(Refusal.EMPLOYEE_NOT_FOUND);
        assertShows(400, "No se encuentra a «0499». Elige una persona de la lista.", post("/assignments", "target=person&person=0499&schedule=s1&start=2026-12-21"));
    }

    @Test
    void employeesAreListedWithTheirSituation() throws Exception {
        assertShows(200, "Baja 30/11/2026", get("/employees"));
        assertShows(200, "1 activo · 1 de baja", get("/employees"));
        assertShows(200, "0 activos · 1 de baja", get("/employees?situation=De+baja"));
    }

    @Test
    void createsAnEmployee() throws Exception {
        assertShows(200, "Sara Ramos", post("/employees", "code=0403&firstName=Sara&lastName=Ramos&department=Oficina&hiredOn=2026-12-21"));
        assertEquals(3, backend.employees.size());
    }

    @Test
    void repeatedCodeIsExplained() throws Exception {
        backend.refusal = Optional.of(Refusal.EMPLOYEE_CODE_TAKEN);
        assertShows(400, "Ese código ya es de Ana Suárez.", post("/employees", "code=0101&firstName=Sara&lastName=Ramos&department=Oficina&hiredOn=2026-12-21"));
    }

    @Test
    void terminatesAnEmployment() throws Exception {
        assertShows(400, "La baja no puede ser anterior al alta (03/02/2025).", post("/employees/0101/termination", "lastDay=2020-01-01"));
        assertShows(200, "Hasta el 31/12/2026", post("/employees/0101/termination", "lastDay=2026-12-31"));
    }

    @Test
    void unknownPagesAreExplained() throws Exception {
        assertShows(404, "Esta página no existe", get("/nothing"));
    }

    @Test
    void servesTheStyleAndTheHealth() throws Exception {
        assertEquals(200, get("/admin.css").statusCode());
        assertShows(200, "OK", get("/health"));
    }
}
