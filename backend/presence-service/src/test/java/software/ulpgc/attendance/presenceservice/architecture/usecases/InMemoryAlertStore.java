package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.ports.AlertStore;

import java.util.LinkedHashMap;
import java.util.Map;

public class InMemoryAlertStore implements AlertStore {
    private final Map<String, Alert> alerts = new LinkedHashMap<>();

    @Override
    public void save(String id, Alert alert) {
        alerts.put(id, alert);
    }

    @Override
    public Map<String, Alert> all() {
        return new LinkedHashMap<>(alerts);
    }

    @Override
    public boolean delete(String id) {
        return alerts.remove(id) != null;
    }
}
