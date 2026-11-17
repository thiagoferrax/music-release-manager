package service;

import model.Album;
import model.Language;
import model.Release;
import model.Track;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CatalogueTest {

    private static final LocalDate TODAY = LocalDate.now();

    private static Release album(String title, int daysAhead) {
        return new Album(title, TODAY.plusDays(daysAhead), List.of());
    }

    @Test
    void latestReturnsAtMostFiveNewestFirst() {
        Catalogue catalogue = new Catalogue();
        for (int i = 1; i <= 6; i++) catalogue.addRelease(album("Album " + i, i));

        Release[] latest = catalogue.latest();

        assertEquals(5, latest.length);
        assertEquals("Album 6", latest[0].title());   // newest
        assertEquals("Album 2", latest[4].title());   // Album 1 (oldest) is dropped
    }

    @Test
    void latestReturnsAllWhenFewerThanFive() {
        Catalogue catalogue = new Catalogue();
        catalogue.addRelease(album("Old", 1));
        catalogue.addRelease(album("New", 2));

        assertArrayEquals(new String[]{"New", "Old"},
                Arrays.stream(catalogue.latest()).map(Release::title).toArray());
    }

    @Test
    void sortsTracksByTitleAndByLength() {
        Catalogue catalogue = new Catalogue();
        catalogue.addTrack(new Track("Lumière", Duration.ofSeconds(245), Language.FR));
        catalogue.addTrack(new Track("Hola", Duration.ofSeconds(185), Language.ES));
        catalogue.addTrack(new Track("Saudade", Duration.ofSeconds(222), Language.PT));

        assertEquals(List.of("Hola", "Lumière", "Saudade"),
                catalogue.sorted(Comparator.comparing(Track::title)).stream().map(Track::title).toList());
        assertEquals(List.of("Hola", "Saudade", "Lumière"),
                catalogue.sorted(Comparator.comparing(Track::length)).stream().map(Track::title).toList());
    }
}