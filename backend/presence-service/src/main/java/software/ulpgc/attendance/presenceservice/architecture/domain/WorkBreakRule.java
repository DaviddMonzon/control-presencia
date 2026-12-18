package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;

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
        List<Integer> firsts = IntStream.range(0, periods.size())
                .filter(index -> index == 0 || !isContinuation(periods.get(index - 1), periods.get(index))).boxed().toList();
        return IntStream.range(0, firsts.size()).mapToObj(block -> new WorkedPeriod(periods.get(firsts.get(block)).start(),
                periods.get(lastOf(block, firsts, periods.size())).end())).toList();
    }

    private static int lastOf(int block, List<Integer> firsts, int size) {
        return (block + 1 < firsts.size() ? firsts.get(block + 1) : size) - 1;
    }

    private boolean isContinuation(WorkedPeriod previous, WorkedPeriod period) {
        return previous.end().map(exit -> Duration.between(exit, period.start()).compareTo(minimum) < 0).orElse(false);
    }
}
