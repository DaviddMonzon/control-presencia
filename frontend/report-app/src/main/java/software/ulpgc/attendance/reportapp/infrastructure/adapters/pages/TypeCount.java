package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.EmployeeIncident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public record TypeCount(String label, long count, boolean selected, boolean none, String link) {
    public static List<TypeCount> of(List<EmployeeIncident> incidents, Query query) {
        TypeCount everything = new TypeCount("Todas", incidents.size(), query.get("type").isEmpty(), false, query.with("type", "").toString());
        return Stream.concat(Stream.of(everything), Arrays.stream(IncidentType.values()).map(type -> of(type, incidents, query))
                .sorted(Comparator.comparing(TypeCount::count).reversed())).toList();
    }

    private static TypeCount of(IncidentType type, List<EmployeeIncident> incidents, Query query) {
        long count = incidents.stream().filter(row -> row.incident().type() == type).count();
        return new TypeCount(SpanishText.of(type), count, query.get("type").equals(type.name()), count == 0, query.with("type", type.name()).toString());
    }
}
