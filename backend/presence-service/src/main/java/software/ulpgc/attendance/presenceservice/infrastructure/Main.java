package software.ulpgc.attendance.presenceservice.infrastructure;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import jakarta.jms.ConnectionFactory;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.RedeliveryPolicy;
import software.ulpgc.attendance.presenceservice.architecture.domain.WorkingTimeLimits;
import software.ulpgc.attendance.presenceservice.architecture.ports.AlertStore;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.presenceservice.architecture.usecases.*;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.endpoints.*;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.HttpAssignmentGateway;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.HttpClockingGateway;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.HttpEmployeeGateway;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.gateways.HttpScheduleGateway;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.messaging.JmsAlertStore;
import software.ulpgc.attendance.presenceservice.infrastructure.adapters.messaging.JmsClockingListener;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

public class Main {
    static void main() {
        HttpEmployeeGateway employees = new HttpEmployeeGateway(env("EMPLOYEE_SERVICE_URL", "http://localhost:8080"));
        RetrievePresenceUseCase presence = new RetrievePresenceUseCase(employees,
                new HttpAssignmentGateway(env("ASSIGNMENT_SERVICE_URL", "http://localhost:8082")),
                new HttpScheduleGateway(env("SCHEDULE_SERVICE_URL", "http://localhost:8081")),
                new HttpClockingGateway(env("CLOCKING_SERVICE_URL", "http://localhost:8083")),
                Duration.parse(env("PRESENCE_TOLERANCE", "PT5M")), limits(), Clock.systemDefaultZone());
        String broker = env("BROKER_URL", "tcp://localhost:61616");
        AlertStore alerts = new JmsAlertStore(brokerAt(broker), "alerts");
        Javalin.create(config -> init(config, employees, presence, alerts)).start(Integer.parseInt(env("PRESENCE_PORT", "8084")));
        new JmsClockingListener(new DetectClockingIncidentsUseCase(new RetrievePresenceReportUseCase(presence, Clock.systemDefaultZone()), alerts,
                Duration.parse(env("ALERT_WINDOW", "PT15M")), Clock.systemDefaultZone()))
                .listenTo(brokerAt("failover:(" + broker + ")"), "clockings", "presence-service");
    }

    private static WorkingTimeLimits limits() {
        WorkingTimeLimits statutory = WorkingTimeLimits.statutory();
        return new WorkingTimeLimits(duration("MIN_REST", statutory.minRest()), duration("MAX_DAILY_WORK", statutory.maxDailyWork()),
                duration("BREAK_AFTER", statutory.breakAfter()), duration("MIN_BREAK", statutory.minBreak()),
                Boolean.parseBoolean(env("CLOCKED_BREAKS", String.valueOf(statutory.clockedBreaks()))));
    }

    private static Duration duration(String name, Duration fallback) {
        return Optional.ofNullable(System.getenv(name)).map(Duration::parse).orElse(fallback);
    }

    private static ConnectionFactory brokerAt(String url) {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(env("BROKER_USER", "broker"), env("BROKER_PASSWORD", "broker"), url);
        factory.setRedeliveryPolicy(redeliveryWithBackOff());
        return factory;
    }

    private static RedeliveryPolicy redeliveryWithBackOff() {
        RedeliveryPolicy policy = new RedeliveryPolicy();
        policy.setInitialRedeliveryDelay(1000);
        policy.setUseExponentialBackOff(true);
        policy.setBackOffMultiplier(2);
        policy.setMaximumRedeliveries(10);
        return policy;
    }

    private static String env(String name, String fallback) {
        return Optional.ofNullable(System.getenv(name)).orElse(fallback);
    }

    static void init(JavalinConfig config, EmployeeGateway employees, RetrievePresenceUseCase presence, AlertStore alerts) {
        RetrievePresenceReportUseCase report = new RetrievePresenceReportUseCase(presence, Clock.systemDefaultZone());
        config.routes.get("/v1/employees/{code}/presence", new RetrievePresenceEndPoint(presence));
        config.routes.get("/v1/employees/{code}/report", new RetrievePresenceReportEndPoint(report));
        config.routes.get("/v1/presence", new RetrieveAllPresencesEndPoint(new RetrieveAllPresencesUseCase(employees, presence)));
        config.routes.get("/v1/incidents", new RetrieveIncidentsEndPoint(new RetrieveIncidentsUseCase(employees, report)));
        config.routes.get("/v1/alerts", new RetrieveAlertsEndPoint(new RetrieveAlertsUseCase(alerts)));
        config.routes.delete("/v1/alerts/{id}", new DeleteAlertEndPoint(new DeleteAlertUseCase(alerts)));
        config.routes.get("/health", context -> context.result("OK"));
        ErrorResponses.registerIn(config);
    }
}
