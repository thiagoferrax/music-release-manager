package service;

import model.*;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TracklistFormatterTest {
    private static final LocalDate NEXT_MONTH = LocalDate.now().plusMonths(1);

    @Test
    void numbersTracksAndShowsLengthsAndTotal() {
        Release album = new Album("Test Album", NEXT_MONTH, List.of(
                new Track("Saudade", Duration.ofSeconds(222), Language.PT),   // 3:42
                new Track("Lumière", Duration.ofSeconds(245), Language.FR)    // 4:05
        ));

        String expected = """
                1. Saudade  3:42
                2. Lumière  4:05
                Total: 7:47""";

        assertEquals(expected, TracklistFormatter.formatTracklist(album));
    }

    @Test
    void padsSecondsWithZero() {
        Release single = new Single("Test Single", NEXT_MONTH, List.of(
                new Track("Hola", Duration.ofSeconds(185), Language.ES)       // 3:05, not 3:5
        ));

        assertTrue(TracklistFormatter.formatTracklist(single).contains("3:05"));
    }

    @Test
    void emptyReleaseShowsOnlyZeroTotal() {
        Release ep = new EP("Empty EP", NEXT_MONTH, List.of());

        assertEquals("Total: 0:00", TracklistFormatter.formatTracklist(ep));
    }

    @Test
    void formatsSingleTrack() {
        Release single = new Single("Test Single", NEXT_MONTH, List.of(
                new Track("Untimed Track", Duration.ofSeconds(120), Language.EN)
        ));

        assertEquals("1. Untimed Track  2:00\nTotal: 2:00", TracklistFormatter.formatTracklist(single));
    }

    @Test
    void formatsThreeTracks() {
        Release ep = new EP("Test EP", NEXT_MONTH, List.of(
                new Track("Track 1", Duration.ofSeconds(120), Language.EN),
                new Track("Track 2", Duration.ofSeconds(100), Language.EN),
                new Track("Track 3", Duration.ofSeconds(90), Language.EN)
        ));

        String expected = """
                1. Track 1  2:00
                2. Track 2  1:40
                3. Track 3  1:30
                Total: 5:10""";

        assertEquals(expected, TracklistFormatter.formatTracklist(ep));
    }

    @Test
    void summaryShowsCountAndTotalLength() {
        Release album = new Album("Test Album", NEXT_MONTH, List.of(
                new Track("Saudade", Duration.ofSeconds(222), Language.PT),
                new Track("Lumière", Duration.ofSeconds(245), Language.FR)));
        assertEquals("2 tracks, 7:47", TracklistFormatter.summary(album));
    }
}