package software.ulpgc.attendance.clockingservice.infrastructure.adapters.messaging;

import jakarta.jms.JMSConsumer;
import jakarta.jms.JMSContext;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.broker.BrokerService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static software.ulpgc.attendance.clockingservice.architecture.model.ClockingOrigin.TERMINAL;

class JmsClockingPublisherTest {
    private static final Clocking ENTRY = Clocking.in("E-001", LocalDateTime.of(2026, 1, 5, 8, 0), TERMINAL);
    private final BrokerService broker = new BrokerService();
    private final ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory("vm://clockings?create=false");

    @BeforeEach
    void startBroker() throws Exception {
        broker.setBrokerName("clockings");
        broker.setPersistent(false);
        broker.setUseJmx(false);
        broker.start();
    }

    @AfterEach
    void stopBroker() throws Exception {
        broker.stop();
    }

    @Test
    void publishesTheClockingAsJsonInTheTopic() {
        try (JMSContext context = factory.createContext()) {
            JMSConsumer subscriber = context.createConsumer(context.createTopic("clockings"));
            new JmsClockingPublisher(factory, "clockings").publish("c-1", ENTRY);
            assertEquals("{\"id\":\"c-1\",\"employee\":\"E-001\",\"time\":\"2026-01-05T08:00\",\"type\":\"IN\",\"origin\":\"TERMINAL\"}",
                    subscriber.receiveBody(String.class, 5000));
        }
    }

    @Test
    void unavailableBrokerDoesNotStopTheRegistration() {
        JmsClockingPublisher publisher = new JmsClockingPublisher(new ActiveMQConnectionFactory("vm://missing?create=false"), "clockings");
        assertDoesNotThrow(() -> publisher.publish("c-1", ENTRY));
    }
}
