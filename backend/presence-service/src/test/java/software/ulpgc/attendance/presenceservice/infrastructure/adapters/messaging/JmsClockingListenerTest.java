package software.ulpgc.attendance.presenceservice.infrastructure.adapters.messaging;

import jakarta.jms.JMSContext;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.broker.BrokerService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.domain.WorkingTimeLimits;
import software.ulpgc.attendance.presenceservice.architecture.model.*;
import software.ulpgc.attendance.presenceservice.architecture.ports.ClockingGateway;
import software.ulpgc.attendance.presenceservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.presenceservice.architecture.usecases.DetectClockingIncidentsUseCase;
import software.ulpgc.attendance.presenceservice.architecture.usecases.InMemoryAlertStore;
import software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceReportUseCase;
import software.ulpgc.attendance.presenceservice.architecture.usecases.RetrievePresenceUseCase;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JmsClockingListenerTest {
    private static final LocalDateTime ENTRY = LocalDateTime.of(2026, 1, 5, 8, 10);
    private static final Clock CLOCK = Clock.fixed(ENTRY.plusMinutes(1).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
    private static final EmployeeGateway EMPLOYEES = new EmployeeGateway() {
        @Override
        public Optional<Employment> employmentOf(String code) {
            return Optional.of(new Employment(LocalDate.of(2020, 1, 1), Optional.empty()));
        }

        @Override
        public List<String> codes() {
            return List.of("E-001");
        }
    };
    private final BrokerService broker = new BrokerService();
    private final ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory("vm://listener?create=false");
    private final InMemoryAlertStore alerts = new InMemoryAlertStore();
    private JMSContext listening;

    @BeforeEach
    void startBrokerAndListener() throws Exception {
        broker.setBrokerName("listener");
        broker.setPersistent(false);
        broker.setUseJmx(false);
        broker.start();
        listening = new JmsClockingListener(useCase()).listenTo(factory, "clockings", "presence-service");
    }

    @AfterEach
    void stopBroker() throws Exception {
        broker.stop();
    }

    private DetectClockingIncidentsUseCase useCase() {
        return useCase((code, from, to) -> List.of(Clocking.in(ENTRY)));
    }

    private DetectClockingIncidentsUseCase useCase(ClockingGateway clockings) {
        RetrievePresenceUseCase presence = new RetrievePresenceUseCase(EMPLOYEES, (code, date) -> Optional.of("office"),
                (id, from, to) -> Optional.of(List.of(new ScheduledPeriod(ENTRY.withMinute(0), ENTRY.withHour(15)))),
                clockings, Duration.ofMinutes(5), WorkingTimeLimits.statutory(), CLOCK);
        return new DetectClockingIncidentsUseCase(new RetrievePresenceReportUseCase(presence, CLOCK), alerts, Duration.ofMinutes(15), CLOCK);
    }

    private void publish(String body) {
        try (JMSContext context = factory.createContext()) {
            context.createProducer().send(context.createTopic("clockings"), body);
        }
    }

    private int pendingAlertsAfterWaiting() throws InterruptedException {
        for (int attempt = 0; attempt < 50 && alerts.all().isEmpty(); attempt++) Thread.sleep(100);
        return alerts.all().size();
    }

    @Test
    void publishedLateEntryEndsAsAnAlert() throws InterruptedException {
        publish("{\"id\":\"c-1\",\"employee\":\"E-001\",\"time\":\"2026-01-05T08:10\",\"type\":\"IN\",\"origin\":\"TERMINAL\"}");
        assertEquals(1, pendingAlertsAfterWaiting());
    }

    @Test
    void entryPublishedWhilePresenceIsDownArrivesWhenItListensAgain() throws InterruptedException {
        listening.close();
        publish("{\"id\":\"c-1\",\"employee\":\"E-001\",\"time\":\"2026-01-05T08:10\",\"type\":\"IN\"}");
        listening = new JmsClockingListener(useCase()).listenTo(factory, "clockings", "presence-service");
        assertEquals(1, pendingAlertsAfterWaiting());
    }

    @Test
    void invalidMessageIsIgnoredAndListeningContinues() throws InterruptedException {
        publish("not json");
        publish("{\"id\":\"c-1\",\"employee\":\"E-001\",\"time\":\"yesterday\",\"type\":\"IN\"}");
        publish("{\"employee\":\"E-001\",\"time\":\"2026-01-05T08:10\",\"type\":\"IN\"}");
        publish("{\"id\":\"c-2\",\"employee\":\"E-001\",\"time\":\"2026-01-05T08:10\",\"type\":\"IN\"}");
        assertEquals(1, pendingAlertsAfterWaiting());
    }

    @Test
    void clockingIsDeliveredAgainWhenAnotherServiceIsDown() throws InterruptedException {
        listening.close();
        AtomicInteger calls = new AtomicInteger();
        listening = new JmsClockingListener(useCase((code, from, to) -> {
            if (calls.incrementAndGet() == 1) throw new UncheckedIOException("Clocking service unavailable", new IOException());
            return List.of(Clocking.in(ENTRY));
        })).listenTo(factory, "clockings", "presence-service");
        publish("{\"id\":\"c-1\",\"employee\":\"E-001\",\"time\":\"2026-01-05T08:10\",\"type\":\"IN\"}");
        assertEquals(1, pendingAlertsAfterWaiting());
        assertTrue(calls.get() > 1);
    }
}
