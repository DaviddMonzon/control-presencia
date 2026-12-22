package software.ulpgc.attendance.adminapp.architecture.ports;

import software.ulpgc.attendance.adminapp.architecture.model.Assignment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AssignmentGateway {
    List<Assignment> all();

    void create(Assignment assignment);

    Optional<Assignment> applicableTo(String code, LocalDate date);
}
