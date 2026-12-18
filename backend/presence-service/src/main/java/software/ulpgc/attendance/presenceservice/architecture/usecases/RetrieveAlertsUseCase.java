package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.ports.AlertStore;

import java.util.Map;

public class RetrieveAlertsUseCase {
    private final AlertStore store;

    public RetrieveAlertsUseCase(AlertStore store) {
        this.store = store;
    }

    public Map<String, Alert> execute() {
        return store.all();
    }
}
