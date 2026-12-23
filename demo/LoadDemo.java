import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class LoadDemo {
    private static final String EMPLOYEES = env("EMPLOYEE_SERVICE_URL", "http://localhost:8080") + "/v1/employees";
    private static final String SCHEDULES = env("SCHEDULE_SERVICE_URL", "http://localhost:8081") + "/v1/schedules";
    private static final String ASSIGNMENTS = env("ASSIGNMENT_SERVICE_URL", "http://localhost:8082") + "/v1/assignments";
    private static final String CLOCKINGS = env("CLOCKING_SERVICE_URL", "http://localhost:8083") + "/v1/clockings";
    private static final String TERMINAL_KEY = env("TERMINAL_KEY", "local-terminal-key");
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final Random RANDOM = new Random(11);
    private static final LocalDateTime NOW = LocalDateTime.now();
    private static final LocalDate MONDAY = NOW.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    private static final LocalDate START = MONDAY.minusWeeks(2);
    private static final LocalDate LAST_DAY_OF_IVAN = MONDAY.minusDays(3);
    private static final Pattern PERIOD = Pattern.compile("\"start\":\"([^\"]+)\",\"end\":\"([^\"]+)\"");
    private static final Pattern ID = Pattern.compile("\"id\":\"([^\"]+)\"");

    record Person(String code, String firstName, String lastName, String department, String hiredOn) {
    }

    record Period(LocalDateTime start, LocalDateTime end) {
    }

    private static final List<Person> PEOPLE = List.of(
            new Person("0101", "Ana", "Suárez", "Oficina", "2025-02-03"),
            new Person("0102", "Luis", "Ortega", "Oficina", "2025-02-03"),
            new Person("0103", "Marta", "Vega", "Oficina", "2025-09-15"),
            new Person("0201", "Carlos", "Díaz", "Restaurante", "2025-05-12"),
            new Person("0202", "Lucía", "Santana", "Restaurante", "2026-06-01"),
            new Person("0203", "Raúl", "Melián", "Restaurante", "2026-06-01"),
            new Person("0301", "Pedro", "Quintana", "Planta", "2025-03-10"),
            new Person("0302", "Elena", "Cruz", "Planta", "2026-01-12"),
            new Person("0401", "Nuria", "Torres", "Urgencias", "2025-03-10"),
            new Person("0402", "Iván", "Medina", "Urgencias", "2026-03-02"));

    static void main() {
        if (isLoaded()) {
            IO.println("Los datos de demostración ya estaban cargados: no se ha cambiado nada.");
            return;
        }
        String office = createSchedule("""
                {"type":"continuous","name":"Oficina","days":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY"],
                 "slot":{"start":"08:00","length":"PT7H"}}""");
        String restaurant = createSchedule("""
                {"type":"split","name":"Restaurante","days":["TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"],
                 "morning":{"start":"12:00","length":"PT4H"},"afternoon":{"start":"20:00","length":"PT3H30M"}}""");
        String ward = createSchedule("""
                {"type":"rotating","name":"Planta","start":"2026-01-05","rotation":[
                 {"name":"Mañana","slot":{"start":"07:00","length":"PT8H"}},{"name":"Tarde","slot":{"start":"15:00","length":"PT8H"}},
                 {"name":"Noche","slot":{"start":"23:00","length":"PT8H"}},null]}""");
        String emergency = createSchedule("""
                {"type":"on-call","name":"Urgencias","cycle":{"start":"2026-01-05","length":4},"slot":{"start":"08:00","length":"PT24H"}}""");
        PEOPLE.forEach(LoadDemo::createEmployee);
        assign("department", "Oficina", office);
        assign("department", "Restaurante", restaurant);
        assign("department", "Planta", ward);
        assign("department", "Urgencias", emergency);
        assign("employee", "0203", office);
        IO.println("Creados 4 horarios, " + PEOPLE.size() + " personas y 5 asignaciones. Registrando fichajes…");
        int clockings = Stream.of(clock("0101", office, MONDAY.minusDays(1)), clock("0102", office, NOW.toLocalDate()), clock("0103", office, NOW.toLocalDate()),
                clock("0201", restaurant, NOW.toLocalDate()), clock("0202", restaurant, NOW.toLocalDate()), clock("0203", office, NOW.toLocalDate()),
                clock("0301", ward, NOW.toLocalDate()), clock("0302", ward, NOW.toLocalDate()),
                clock("0401", emergency, NOW.toLocalDate()), clock("0402", emergency, LAST_DAY_OF_IVAN)).mapToInt(Integer::intValue).sum();
        post(EMPLOYEES + "/0402/termination", "{\"date\":\"%s\"}".formatted(LAST_DAY_OF_IVAN));
        IO.println("Registrados " + clockings + " fichajes desde el " + START + ". Ana Suárez (0101) no ha fichado esta semana.");
    }

    private static boolean isLoaded() {
        return send(HttpRequest.newBuilder(URI.create(EMPLOYEES + "/0101")).build()).statusCode() == 200
                || get(SCHEDULES).contains("\"name\":\"Oficina\"");
    }

    private static String createSchedule(String json) {
        return ID.matcher(post(SCHEDULES, json)).results().findFirst().orElseThrow().group(1);
    }

    private static void createEmployee(Person person) {
        post(EMPLOYEES, "{\"code\":\"%s\",\"firstName\":\"%s\",\"lastName\":\"%s\",\"department\":\"%s\",\"hiredOn\":\"%s\"}"
                .formatted(person.code(), person.firstName(), person.lastName(), person.department(), person.hiredOn()));
    }

    private static void assign(String field, String assignee, String schedule) {
        post(ASSIGNMENTS, "{\"%s\":\"%s\",\"scheduleId\":\"%s\",\"start\":\"%s\"}".formatted(field, assignee, schedule, START));
    }

    private static int clock(String employee, String schedule, LocalDate last) {
        String url = SCHEDULES + "/" + schedule + "/periods?from=" + START.atStartOfDay() + "&to=" + last.plusDays(1).atStartOfDay();
        List<LocalDateTime> times = PERIOD.matcher(get(url)).results().map(LoadDemo::toPeriod).filter(period -> !period.start().isBefore(START.atStartOfDay()))
                .map(LoadDemo::worked).flatMap(Optional::stream).flatMap(period -> Stream.of(period.start(), period.end())).toList();
        int sent = 0;
        while (sent < times.size() && times.get(sent).isBefore(NOW)) {
            clock(employee, sent % 2 == 0 ? "IN" : "OUT", times.get(sent));
            sent++;
        }
        return sent;
    }

    private static Period toPeriod(MatchResult found) {
        return new Period(LocalDateTime.parse(found.group(1)), LocalDateTime.parse(found.group(2)));
    }

    private static Optional<Period> worked(Period period) {
        LocalDateTime start = period.start().minusMinutes(RANDOM.nextInt(7));
        LocalDateTime end = period.end().plusMinutes(RANDOM.nextInt(6));
        return switch (RANDOM.nextInt(16)) {
            case 0 -> Optional.empty();
            case 1, 2 -> Optional.of(new Period(period.start().plusMinutes(12 + RANDOM.nextInt(20)), end));
            case 3 -> Optional.of(new Period(start, period.end().minusMinutes(35)));
            default -> Optional.of(new Period(start, end));
        };
    }

    private static void clock(String employee, String type, LocalDateTime time) {
        check(send(HttpRequest.newBuilder(URI.create(CLOCKINGS)).header("Terminal-Key", TERMINAL_KEY)
                .POST(HttpRequest.BodyPublishers.ofString("{\"employee\":\"%s\",\"type\":\"%s\",\"origin\":\"TERMINAL\",\"time\":\"%s\"}".formatted(employee, type, time))).build()));
    }

    private static String get(String url) {
        return check(send(HttpRequest.newBuilder(URI.create(url)).build()));
    }

    private static String post(String url, String json) {
        return check(send(HttpRequest.newBuilder(URI.create(url)).POST(HttpRequest.BodyPublishers.ofString(json)).build()));
    }

    private static String check(HttpResponse<String> response) {
        if (response.statusCode() < 300) return response.body();
        throw new IllegalStateException(response.request().uri() + " ha respondido " + response.statusCode() + ": " + response.body());
    }

    private static HttpResponse<String> send(HttpRequest request) {
        try {
            return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IllegalStateException("Sin conexión con " + request.uri() + ": arranca antes los servicios.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).filter(value -> !value.isBlank()).orElse(fallback);
    }
}
