package software.ulpgc.attendance.reportapp.architecture.ports;

import software.ulpgc.attendance.reportapp.architecture.model.Alert;

import java.util.List;

public interface AlertGateway {
    List<Alert> all();

    void dismiss(String id);
}
