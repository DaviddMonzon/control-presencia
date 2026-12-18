package software.ulpgc.attendance.clockingservice.architecture.model;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public record ClockingChain(List<SealedClocking> links) {
    public ClockingChain {
        if (links == null) throw new IllegalArgumentException("Missing links");
        links = List.copyOf(links);
    }

    public int size() {
        return links.size();
    }

    public Seal head() {
        return links.isEmpty() ? Seal.initial() : links.getLast().seal();
    }

    public boolean isIntact() {
        return firstBrokenLink().isEmpty();
    }

    public Optional<SealedClocking> firstBrokenLink() {
        return IntStream.range(0, links.size()).filter(index -> !isSound(index)).mapToObj(links::get).findFirst();
    }

    private boolean isSound(int index) {
        return links.get(index).isIntact() && links.get(index).previous().equals(previousOf(index));
    }

    private Seal previousOf(int index) {
        return index == 0 ? Seal.initial() : links.get(index - 1).seal();
    }
}
