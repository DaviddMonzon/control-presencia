package software.ulpgc.attendance.presenceservice.infrastructure.adapters.messaging;

import com.google.gson.Gson;
import jakarta.jms.*;
import software.ulpgc.attendance.presenceservice.architecture.model.Clocking;
import software.ulpgc.attendance.presenceservice.architecture.model.ClockingType;
import software.ulpgc.attendance.presenceservice.architecture.usecases.DetectClockingIncidentsUseCase;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;

import static java.lang.System.Logger.Level.WARNING;

public class JmsClockingListener implements MessageListener {
    private static final System.Logger LOGGER = System.getLogger(JmsClockingListener.class.getName());
    private final DetectClockingIncidentsUseCase useCase;

    public JmsClockingListener(DetectClockingIncidentsUseCase useCase) {
        this.useCase = useCase;
    }

    public JMSContext listenTo(ConnectionFactory factory, String topic, String subscriber) {
        JMSContext context = factory.createContext();
        context.setClientID(subscriber);
        context.createDurableConsumer(context.createTopic(topic), subscriber).setMessageListener(this);
        return context;
    }

    @Override
    public void onMessage(Message message) {
        try {
            ClockingJson clocking = new Gson().fromJson(message.getBody(String.class), ClockingJson.class);
            useCase.execute(clocking.id(), clocking.employee(), clocking.toClocking());
        } catch (UncheckedIOException | JMSRuntimeException e) {
            LOGGER.log(WARNING, "Clocking message will be delivered again", e);
            throw e;
        } catch (Exception e) {
            LOGGER.log(WARNING, "Clocking message ignored", e);
        }
    }

    private record ClockingJson(String id, String employee, String time, String type) {
        Clocking toClocking() {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Missing clocking id");
            return new Clocking(LocalDateTime.parse(time), ClockingType.valueOf(type));
        }
    }
}
