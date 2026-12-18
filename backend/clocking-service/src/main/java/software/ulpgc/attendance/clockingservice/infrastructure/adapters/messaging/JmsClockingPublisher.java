package software.ulpgc.attendance.clockingservice.infrastructure.adapters.messaging;

import com.google.gson.Gson;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSRuntimeException;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingPublisher;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.ClockingDto;

import static java.lang.System.Logger.Level.WARNING;

public class JmsClockingPublisher implements ClockingPublisher {
    private static final System.Logger LOGGER = System.getLogger(JmsClockingPublisher.class.getName());
    private final ConnectionFactory factory;
    private final String topic;

    public JmsClockingPublisher(ConnectionFactory factory, String topic) {
        this.factory = factory;
        this.topic = topic;
    }

    @Override
    public void publish(String id, Clocking clocking) {
        try (JMSContext context = factory.createContext()) {
            context.createProducer().send(context.createTopic(topic), new Gson().toJson(ClockingDto.from(id, clocking)));
        } catch (JMSRuntimeException e) {
            LOGGER.log(WARNING, "Clocking " + id + " stored but not published", e);
        }
    }
}
