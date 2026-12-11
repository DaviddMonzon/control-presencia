package software.ulpgc.attendance.assignmentservice.architecture.ports;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;

import java.util.Map;
import java.util.Optional;

public interface AssignmentStore {
    void save(String id, Assignment assignment);

    void update(String id, Assignment assignment);

    Optional<Assignment> load(String id);

    Map<String, Assignment> all();
}
