package software.ulpgc.attendance.clockingservice.infrastructure;

import com.zaxxer.hikari.HikariDataSource;
import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingPublisher;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingStore;
import software.ulpgc.attendance.clockingservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.clockingservice.architecture.usecases.*;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.gateways.HttpEmployeeGateway;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.messaging.JmsClockingPublisher;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.persistence.PostgresClockingStore;

import javax.sql.DataSource;
import java.time.Clock;
import java.sql.SQLException;
import java.util.Optional;

import static java.lang.System.Logger.Level.WARNING;

public class Main {
    private static final System.Logger LOGGER = System.getLogger(Main.class.getName());

    static void main() throws SQLException {
        ClockingStore store = new PostgresClockingStore(dataSource());
        EmployeeGateway employees = new HttpEmployeeGateway(env("EMPLOYEE_SERVICE_URL", "http://localhost:8080"));
        ClockingPublisher publisher = new JmsClockingPublisher(broker(), "clockings");
        Javalin.create(config -> init(config, store, employees, publisher, terminalKey())).start(Integer.parseInt(env("CLOCKING_PORT", "8083")));
    }

    private static DataSource dataSource() {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(env("CLOCKING_DB_URL", "jdbc:postgresql://localhost:5432/clockings"));
        dataSource.setUsername(env("CLOCKING_DB_USER", "clocking"));
        dataSource.setPassword(env("CLOCKING_DB_PASSWORD", "clocking"));
        return dataSource;
    }

    private static ConnectionFactory broker() {
        return new ActiveMQConnectionFactory(env("BROKER_USER", "broker"), env("BROKER_PASSWORD", "broker"),
                env("BROKER_URL", "tcp://localhost:61616"));
    }

    private static String terminalKey() {
        String key = env("TERMINAL_KEY", "");
        if (!key.isBlank()) return key;
        LOGGER.log(WARNING, "TERMINAL_KEY is not set: using the default key, which must not be used in production");
        return "local-terminal-key";
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).orElse(fallback);
    }

    static void init(JavalinConfig config, ClockingStore store, EmployeeGateway employees, ClockingPublisher publisher, String terminalKey) {
        ClockingRegistration registration = new ClockingRegistration(store, employees, publisher);
        Clock clock = Clock.systemDefaultZone();
        config.routes.post("/v1/clockings", new TerminalEndPoint(terminalKey, new RegisterOfflineClockingEndPoint(new RegisterOfflineClockingUseCase(registration, clock))));
        config.routes.post("/v2/clockings", new RegisterClockingEndPoint(new RegisterClockingUseCase(registration, clock)));
        config.routes.get("/v1/clockings", new RetrieveAllClockingsEndPoint(new RetrieveAllClockingsUseCase(store)));
        config.routes.get("/v1/clockings/{id}", new RetrieveClockingEndPoint(new RetrieveClockingUseCase(store)));
        config.routes.get("/v1/employees/{code}/clockings",
                new RetrieveEmployeeClockingsEndPoint(new RetrieveEmployeeClockingsUseCase(store, employees)));
        config.routes.get("/v1/employees/{code}/clockings/months/{month}",
                new RetrieveMonthlyClockingsEndPoint(new RetrieveMonthlyClockingsUseCase(store, employees)));
        config.routes.get("/v1/employees/{code}/clockings/chain",
                new RetrieveClockingChainEndPoint(new RetrieveClockingChainUseCase(store, employees)));
        config.routes.get("/health", context -> context.result("OK"));
        ErrorResponses.registerIn(config);
    }
}
