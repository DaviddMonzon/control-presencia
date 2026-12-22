package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageTest {
    private static List<Integer> numbers(int size) {
        return IntStream.rangeClosed(1, size).boxed().toList();
    }

    @Test
    void takesTheRequestedPage() {
        Page<Integer> page = Page.of(numbers(120), 3);
        assertEquals(numbers(120).subList(100, 120), page.items());
        assertEquals(101, page.first());
        assertEquals(3, page.last());
    }

    @Test
    void pageOutOfRangeIsTheNearestOne() {
        assertEquals(3, Page.of(numbers(120), 9).number());
        assertEquals(1, Page.of(numbers(120), 0).number());
    }

    @Test
    void emptyListHasOneEmptyPage() {
        assertEquals(new Page<>(List.of(), 1, 0), Page.of(List.of(), 1));
    }
}
