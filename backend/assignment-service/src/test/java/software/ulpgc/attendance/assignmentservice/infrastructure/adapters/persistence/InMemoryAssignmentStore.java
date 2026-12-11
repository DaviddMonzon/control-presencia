package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.persistence;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;
import software.ulpgc.attendance.assignmentservice.architecture.usecases.AssignmentNotFoundException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryAssignmentStore implements AssignmentStore {
    private final Map<String, Assignment> assignments = new LinkedHashMap<>();

    @Override
    public void save(String id, Assignment assignment) {
        if (assignments.containsKey(id)) throw new IllegalStateException("Duplicated assignment: " + id);
        assignments.put(id, assignment);
    }

    @Override
    public void update(String id, Assignment assignment) {
        if (!assignments.containsKey(id)) throw new AssignmentNotFoundException(id);
        assignments.put(id, assignment);
    }

    @Override
    public Optional<Assignment> load(String id) {
        return Optional.ofNullable(assignments.get(id));
    }

    @Override
    public Map<String, Assignment> all() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(assignments));
    }
}
