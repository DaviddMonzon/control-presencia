package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.ports.ScheduleGateway;

import java.util.Set;

public class FakeScheduleGateway implements ScheduleGateway {
    private static final Set<String> SCHEDULES = Set.of("office", "restaurant", "ward");

    @Override
    public boolean exists(String id) {
        return SCHEDULES.contains(id);
    }
}
