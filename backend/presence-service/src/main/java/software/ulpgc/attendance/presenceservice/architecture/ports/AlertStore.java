package software.ulpgc.attendance.presenceservice.architecture.ports;

import software.ulpgc.attendance.presenceservice.architecture.model.Alert;

import java.util.Map;

public interface AlertStore {
    void save(String id, Alert alert);

    Map<String, Alert> all();

    boolean delete(String id);
}
