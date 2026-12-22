package software.ulpgc.attendance.reportapp.architecture.usecases;

import software.ulpgc.attendance.reportapp.architecture.ports.AlertGateway;

import java.util.List;

public class DismissAlertsUseCase {
    private final AlertGateway alerts;

    public DismissAlertsUseCase(AlertGateway alerts) {
        this.alerts = alerts;
    }

    public void execute(List<String> ids) {
        ids.forEach(alerts::dismiss);
    }
}
