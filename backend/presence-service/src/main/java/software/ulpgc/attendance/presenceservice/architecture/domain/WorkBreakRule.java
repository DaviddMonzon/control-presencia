package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.MISSING_BREAK;

public record WorkBreakRule(Duration after, Duration minimum) implements IncidentRule {
    public WorkBreakRule {
        if (after == null || !after.isPositive()) throw new IllegalArgumentException("Invalid work before a break");
        if (minimum == null || !minimum.isPositive()) throw new IllegalArgumentException("Invalid minimum break");
    }

    @Override
    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return blocksOf(new OrdinaryWork(scheduled, worked).periods()).stream().filter(block -> block.length().compareTo(after) > 0)
                .flatMap(block -> block.end().stream()).map(exit -> new Incident(MISSING_BREAK, exit)).toList();
    }

    private List<WorkedPeriod> blocksOf(List<WorkedPeriod> periods) {
        return periods.stream().reduce(List.of(), this::join, (first, second) -> second);
    }

    private List<WorkedPeriod> join(List<WorkedPeriod> blocks, WorkedPeriod period) {
        return blocks.isEmpty() || !isContinuation(blocks.getLast(), period) ? append(blocks, period)
                : append(blocks.subList(0, blocks.size() - 1), new WorkedPeriod(blocks.getLast().start(), period.end()));
    }

    private boolean isContinuation(WorkedPeriod block, WorkedPeriod period) {
        return block.end().map(exit -> Duration.between(exit, period.start()).compareTo(minimum) < 0).orElse(false);
    }

    private static List<WorkedPeriod> append(List<WorkedPeriod> blocks, WorkedPeriod period) {
        return Stream.concat(blocks.stream(), Optional.of(period).stream()).toList();
    }
}
