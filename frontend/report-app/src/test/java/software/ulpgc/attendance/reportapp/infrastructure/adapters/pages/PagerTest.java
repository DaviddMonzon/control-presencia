package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PagerTest {
    private static Pager pagerOf(int total, int number) {
        return Pager.of(Page.of(IntStream.range(0, total).boxed().toList(), number), new Query("/day", Map.of("text", "ana")));
    }

    private static List<String> labels(Pager pager) {
        return pager.steps().stream().map(Pager.Step::label).toList();
    }

    @Test
    void singlePageOnlyShowsTheTotal() {
        assertEquals(new Pager("7 en total", "", "", List.of()), pagerOf(7, 1));
    }

    @Test
    void longListSkipsThePagesInTheMiddle() {
        Pager pager = pagerOf(600, 5);
        assertEquals("201–250 de 600", pager.range());
        assertEquals(List.of("1", "…", "4", "5", "6", "…", "12"), labels(pager));
    }

    @Test
    void linksKeepTheFilters() {
        assertEquals("", pagerOf(120, 1).previous());
        assertEquals("/day?page=2&text=ana", pagerOf(120, 1).next());
        assertEquals("", pagerOf(120, 3).next());
    }
}
