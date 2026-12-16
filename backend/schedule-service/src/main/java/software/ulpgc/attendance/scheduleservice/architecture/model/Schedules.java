package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.util.List;

public class Schedules {
    public static DaysStep<SlotStep<ContinuousSchedule>> continuous(String name) {
        return new DaysStep<>(days -> new SlotStep<>(slot -> new ContinuousSchedule(name, days, slot)));
    }

    public static DaysStep<SlotStep<AfternoonStep>> split(String name) {
        return new DaysStep<>(days -> new SlotStep<>(morning -> new AfternoonStep(name, days, morning)));
    }

    public static StartStep<RotationStep> rotating(String name) {
        return new StartStep<>(start -> new RotationStep(name, start, List.of()));
    }

    public static StartStep<CycleStep> onCall(String name) {
        return new StartStep<>(start -> new CycleStep(name, start));
    }
}
