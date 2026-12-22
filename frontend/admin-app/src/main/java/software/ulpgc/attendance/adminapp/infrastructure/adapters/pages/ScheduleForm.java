package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.ContinuousSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.SplitSchedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public record ScheduleForm(ScheduleType type, String name, List<String> days, SlotForm first, SlotForm second, String start, String every, List<ShiftForm> rotation) {
    public static ScheduleForm empty(LocalDate today) {
        return new ScheduleForm(ScheduleType.CONTINUOUS, "", List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"), new SlotForm("08:00", "7"),
                new SlotForm("17:00", "3"), today.toString(), "", List.of(new ShiftForm(0, 1, false, "", new SlotForm("", ""))));
    }

    public static ScheduleForm of(Form form) {
        return new ScheduleForm(ScheduleType.of(form.get("type")), form.get("name"), form.all("day"), new SlotForm(form.get("start"), form.get("length")),
                new SlotForm(form.get("secondStart"), form.get("secondLength")), form.get("from"), form.get("every"), ShiftForm.all(form));
    }

    public ScheduleForm with(ScheduleType other) {
        return new ScheduleForm(other, name, days, first, second, start, every, rotation);
    }

    public ScheduleForm withDay(boolean off) {
        ShiftForm added = new ShiftForm(rotation.size(), rotation.size() + 1, off, "", new SlotForm("", ""));
        return withRotation(Stream.concat(rotation.stream(), Stream.of(added)).toList());
    }

    public ScheduleForm withoutDay(int index) {
        List<ShiftForm> kept = rotation.stream().filter(shift -> shift.index() != index).toList();
        return withRotation(IntStream.range(0, kept.size()).mapToObj(position -> kept.get(position).at(position)).toList());
    }

    private ScheduleForm withRotation(List<ShiftForm> changed) {
        return new ScheduleForm(type, name, days, first, second, start, every, changed);
    }

    public Map<String, String> validate() {
        Errors errors = new Errors().check(!name.isEmpty(), "name", "Falta el nombre.");
        switch (type) {
            case CONTINUOUS -> checkWeek(errors);
            case SPLIT -> checkSplit(errors);
            case ROTATING -> checkRotation(errors);
            case ON_CALL -> checkGuard(errors);
        }
        return errors.all();
    }

    private void checkWeek(Errors errors) {
        errors.check(!days.isEmpty(), "days", "Marca al menos un día.");
        first.check(errors, "first");
    }

    private void checkSplit(Errors errors) {
        checkWeek(errors);
        second.check(errors, "second");
        if (first.isValid() && second.isValid()) errors.check(first.toSlot().endsBefore(second.toSlot()), "second",
                "El primer tramo acaba a las " + first.toSlot().end() + ": el segundo tiene que empezar después.");
    }

    private void checkRotation(Errors errors) {
        errors.checkDate(start, "from", "Falta el primer día de la rotación.");
        errors.check(rotation.stream().anyMatch(shift -> !shift.off()), "rotation", "Añade al menos un turno.");
        rotation.forEach(shift -> shift.check(errors));
    }

    private void checkGuard(Errors errors) {
        errors.checkDate(start, "from", "Falta la fecha de la primera guardia.");
        errors.check(every.matches("[1-9]\\d{0,2}"), "every", "Falta cada cuántos días hay guardia.");
        first.check(errors, "first");
    }

    public Schedule toSchedule() {
        return switch (type) {
            case CONTINUOUS -> new ContinuousSchedule(name, week(), first.toSlot());
            case SPLIT -> new SplitSchedule(name, week(), first.toSlot(), second.toSlot());
            case ROTATING -> new RotatingSchedule(name, LocalDate.parse(start), rotation.stream().map(ShiftForm::toShift).toList());
            case ON_CALL -> new OnCallSchedule(name, LocalDate.parse(start), Integer.parseInt(every), first.toSlot());
        };
    }

    private Set<DayOfWeek> week() {
        return days.stream().map(DayOfWeek::valueOf).collect(Collectors.toSet());
    }
}
