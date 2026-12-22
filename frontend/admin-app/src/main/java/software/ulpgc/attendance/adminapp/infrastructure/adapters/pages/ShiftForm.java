package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Shift;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public record ShiftForm(int index, int number, boolean off, String name, SlotForm slot) {
    public static final String OFF = "off";

    public static List<ShiftForm> all(Form form) {
        return IntStream.range(0, form.all("shiftKind").size()).mapToObj(index -> new ShiftForm(index, index + 1, form.at("shiftKind", index).equals(OFF),
                form.at("shiftName", index), new SlotForm(form.at("shiftStart", index), form.at("shiftLength", index)))).toList();
    }

    public ShiftForm at(int position) {
        return new ShiftForm(position, position + 1, off, name, slot);
    }

    public void check(Errors errors) {
        if (off) return;
        errors.check(!name.isEmpty(), "rotation", "Falta el nombre del turno del día " + number + ".");
        slot.check(errors, "rotation");
    }

    public Optional<Shift> toShift() {
        return off ? Optional.empty() : Optional.of(new Shift(name, slot.toSlot()));
    }
}
