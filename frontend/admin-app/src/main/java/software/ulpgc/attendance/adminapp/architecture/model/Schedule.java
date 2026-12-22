package software.ulpgc.attendance.adminapp.architecture.model;

public sealed interface Schedule permits ContinuousSchedule, SplitSchedule, RotatingSchedule, OnCallSchedule {
    String name();
}
