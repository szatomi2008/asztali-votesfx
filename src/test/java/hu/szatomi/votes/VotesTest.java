package hu.szatomi.votes;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VotesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private final List<Vote> votes = List.of(
            new Vote("1", "Katalin", "Nagy", "1980-01-01", "Szeged, Ady Endre utca 1.", "TISZA"),
            new Vote("2", "István", "Nagy", "2000-12-31", "Pécs, Kossuth utca 2.", "FIDESZ"),
            new Vote("3", "Anna", "Kiss", "1950-05-05", "Pécs, Petőfi utca 3.", "FIDESZ"),
            new Vote("4", "Réka", "Tóth", "2001-01-01", "Szeged, Rákóczi út 4.", "Mi Hazánk")
    );

    private List<String> ids(String name, String party, LocalDate from, LocalDate to) {
        return votes.stream()
                .filter(VoteFilter.create(name, party, from, to))
                .map(Vote::getId)
                .toList();
    }

    @Test
    void noFilterShowsEverything() {
        assertEquals(List.of("1", "2", "3", "4"), ids("", "All", null, null));
    }

    @Test
    void nameFilterIgnoresCaseAndSpaces() {
        assertEquals(List.of("1"), ids("  KATA ", "All", null, null));
        assertEquals(List.of("1", "2"), ids("nagy", "All", null, null));
    }

    @Test
    void partyFilter() {
        assertEquals(List.of("2", "3"), ids("", "FIDESZ", null, null));
    }

    @Test
    void birthdayRangeIncludesBoundaries() {
        assertEquals(List.of("1", "2"), ids("", "All", LocalDate.of(1980, 1, 1), LocalDate.of(2000, 12, 31)));
        assertEquals(List.of("1", "2", "4"), ids("", "All", LocalDate.of(1980, 1, 1), null));
        assertEquals(List.of("1", "3"), ids("", "All", null, LocalDate.of(1980, 1, 1)));
    }

    @Test
    void filtersAreCombinedWithAnd() {
        assertEquals(List.of("2"), ids("Nagy", "FIDESZ", LocalDate.of(1950, 1, 1), LocalDate.of(2000, 12, 31)));
    }

    @Test
    void reversedRangeIsInvalid() {
        assertFalse(VoteFilter.isValidRange(LocalDate.of(2000, 1, 1), LocalDate.of(1980, 1, 1)));
        assertTrue(VoteFilter.isValidRange(LocalDate.of(2000, 1, 1), LocalDate.of(2000, 1, 1)));
        assertTrue(VoteFilter.isValidRange(null, null));
    }

    @Test
    void summaryOfDisplayedRows() {
        VoteSummary summary = new VoteSummary(votes, TODAY);

        assertEquals(4, summary.displayed());
        assertEquals("1 (25.0%)", summary.party("TISZA"));
        assertEquals("2 (50.0%)", summary.party("FIDESZ"));
        assertEquals("43", summary.averageAge());
        assertEquals("25", summary.youngest());
        assertEquals("76", summary.oldest());
        assertEquals("Szeged", summary.mostCommonTown());
    }

    @Test
    void summaryOfEmptyResult() {
        VoteSummary summary = new VoteSummary(List.of(), TODAY);

        assertEquals(0, summary.displayed());
        assertEquals("0 (0.0%)", summary.party("TISZA"));
        assertEquals("-", summary.averageAge());
        assertEquals("-", summary.youngest());
        assertEquals("-", summary.oldest());
        assertEquals("-", summary.mostCommonTown());
    }
}
