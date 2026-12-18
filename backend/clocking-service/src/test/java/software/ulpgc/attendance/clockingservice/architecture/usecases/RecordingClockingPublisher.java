package software.ulpgc.attendance.clockingservice.architecture.usecases;

import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.ports.ClockingPublisher;

import java.util.LinkedHashMap;
import java.util.Map;

public class RecordingClockingPublisher implements ClockingPublisher {
    private final Map<String, Clocking> published = new LinkedHashMap<>();

    @Override
    public void publish(String id, Clocking clocking) {
        published.put(id, clocking);
    }

    public Map<String, Clocking> published() {
        return Map.copyOf(published);
    }
}
