package software.ulpgc.attendance.presenceservice.architecture.usecases;

import software.ulpgc.attendance.presenceservice.architecture.ports.AlertStore;

public class DeleteAlertUseCase {
    private final AlertStore store;

    public DeleteAlertUseCase(AlertStore store) {
        this.store = store;
    }

    public void execute(String id) {
        if (!store.delete(id)) throw new AlertNotFoundException(id);
    }
}
