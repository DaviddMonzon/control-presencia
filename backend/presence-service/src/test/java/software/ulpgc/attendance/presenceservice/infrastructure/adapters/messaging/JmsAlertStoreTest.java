package software.ulpgc.attendance.presenceservice.infrastructure.adapters.messaging;

import jakarta.jms.JMSRuntimeException;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.broker.BrokerService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JmsAlertStoreTest {
    private static final Alert LATE = new Alert("E-001", new Incident(IncidentType.LATE_ARRIVAL, LocalDateTime.of(2026, 1, 5, 8, 10)));
    private final BrokerService broker = new BrokerService();
    private final JmsAlertStore store = new JmsAlertStore(new ActiveMQConnectionFactory("vm://alerts?create=false"), "alerts");

    @BeforeEach
    void startBroker() throws Exception {
        broker.setBrokerName("alerts");
        broker.setPersistent(false);
        broker.setUseJmx(false);
        broker.start();
    }

    @AfterEach
    void stopBroker() throws Exception {
        broker.stop();
    }

    @Test
    void savedAlertsArePendingInArrivalOrder() {
        store.save("b", LATE);
        store.save("a", new Alert("E-002", LATE.incident()));
        assertEquals(List.of("b", "a"), List.copyOf(store.all().keySet()));
        assertEquals(LATE, store.all().get("b"));
    }

    @Test
    void readingDoesNotRemoveTheAlerts() {
        store.save("a", LATE);
        store.all();
        assertEquals(Map.of("a", LATE), store.all());
    }

    @Test
    void deletesOnlyTheGivenAlert() {
        store.save("a", LATE);
        store.save("b", LATE);
        assertTrue(store.delete("a"));
        assertEquals(List.of("b"), List.copyOf(store.all().keySet()));
    }

    @Test
    void unknownAlertIsNotDeleted() {
        store.save("a", LATE);
        assertFalse(store.delete("x"));
        assertFalse(store.delete("x' OR id <> 'x"));
        assertEquals(1, store.all().size());
    }

    @Test
    void unavailableBrokerIsReported() {
        JmsAlertStore unavailable = new JmsAlertStore(new ActiveMQConnectionFactory("vm://missing?create=false"), "alerts");
        assertThrows(JMSRuntimeException.class, unavailable::all);
    }
}
