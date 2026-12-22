package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QueryTest {
    private final Query query = new Query("/day", Map.of("date", "2026-12-18", "page", "3"));

    @Test
    void readsAParameterOrItsFallback() {
        assertEquals("2026-12-18", query.get("date"));
        assertEquals("", query.get("text"));
        assertEquals("all", query.get("text", "all"));
    }

    @Test
    void readsThePage() {
        assertEquals(3, query.page());
        assertEquals(1, new Query("/day", Map.of("page", "last")).page());
    }

    @Test
    void changingAFilterGoesBackToTheFirstPage() {
        assertEquals("/day?date=2026-12-18&text=Ana+%26", query.with("text", "Ana &").toString());
    }

    @Test
    void selectingARowKeepsThePage() {
        assertEquals("/day?date=2026-12-18&page=3&selected=0101", query.linkTo("selected", "0101"));
    }

    @Test
    void emptyParametersAreLeftOut() {
        assertEquals("/day", new Query("/day", Map.of("text", "")).toString());
    }
}
