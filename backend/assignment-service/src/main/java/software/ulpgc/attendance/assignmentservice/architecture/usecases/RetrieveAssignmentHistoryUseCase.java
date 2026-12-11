package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public class RetrieveAssignmentHistoryUseCase {
    private final AssignmentStore store;

    public RetrieveAssignmentHistoryUseCase(AssignmentStore store) {
        this.store = store;
    }

    public Map<String, Assignment> execute(Assignee assignee) {
        return store.all().entrySet().stream()
                .filter(entry -> entry.getValue().assignee().equals(assignee))
                .sorted(Comparator.comparing(entry -> entry.getValue().start()))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (first, second) -> first, LinkedHashMap::new));
    }
}
