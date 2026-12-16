package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.gateways;

import software.ulpgc.attendance.assignmentservice.architecture.ports.ScheduleGateway;

public class HttpScheduleGateway implements ScheduleGateway {
    private final ServiceClient client;

    public HttpScheduleGateway(String url) {
        this.client = new ServiceClient(url + "/v1", "Schedule");
    }

    @Override
    public boolean exists(String id) {
        return client.get("schedules", id).isPresent();
    }
}
