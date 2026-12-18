package software.ulpgc.attendance.presenceservice.infrastructure.adapters.messaging;

import com.google.gson.Gson;
import jakarta.jms.*;
import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;
import software.ulpgc.attendance.presenceservice.architecture.ports.AlertStore;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public class JmsAlertStore implements AlertStore {
    private static final long RECEIVE_TIMEOUT = 5000;
    private final ConnectionFactory factory;
    private final String queue;

    public JmsAlertStore(ConnectionFactory factory, String queue) {
        this.factory = factory;
        this.queue = queue;
    }

    @Override
    public void save(String id, Alert alert) {
        try (JMSContext context = factory.createContext()) {
            context.createProducer().setProperty("id", id).send(context.createQueue(queue), new Gson().toJson(AlertJson.from(alert)));
        }
    }

    @Override
    public Map<String, Alert> all() {
        try (JMSContext context = factory.createContext()) {
            return pendingIn(context.createBrowser(context.createQueue(queue)));
        }
    }

    @Override
    public boolean delete(String id) {
        try (JMSContext context = factory.createContext()) {
            Queue alerts = context.createQueue(queue);
            return pendingIn(context.createBrowser(alerts)).containsKey(id)
                    && context.createConsumer(alerts, selectorOf(id)).receive(RECEIVE_TIMEOUT) != null;
        }
    }

    private static String selectorOf(String id) {
        return "id = '" + id.replace("'", "''") + "'";
    }

    private static Map<String, Alert> pendingIn(QueueBrowser browser) {
        Enumeration<?> messages = unchecked(browser::getEnumeration);
        return Collections.list(messages).stream().map(Message.class::cast)
                .collect(toMap(message -> unchecked(() -> message.getStringProperty("id")), JmsAlertStore::alertOf,
                        (first, second) -> first, LinkedHashMap::new));
    }

    private static Alert alertOf(Message message) {
        return new Gson().fromJson(unchecked(() -> message.getBody(String.class)), AlertJson.class).toAlert();
    }

    private static <T> T unchecked(JmsCall<T> call) {
        try {
            return call.get();
        } catch (JMSException e) {
            throw new JMSRuntimeException(e.getMessage(), e.getErrorCode(), e);
        }
    }

    private interface JmsCall<T> {
        T get() throws JMSException;
    }

    private record AlertJson(String employee, String type, String time) {
        static AlertJson from(Alert alert) {
            return new AlertJson(alert.employee(), alert.incident().type().name(), alert.incident().time().toString());
        }

        Alert toAlert() {
            return new Alert(employee, new Incident(IncidentType.valueOf(type), LocalDateTime.parse(time)));
        }
    }
}
