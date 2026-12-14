package model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReleaseTest {

    //changing the list you passed in doesn’t change the release
    @Test
    void testGetTracksReturnsUnmodifiableList() {
        Release release = new Single("Test Single", LocalDate.of(2023, 1, 1), List.of(new Track("Track 1")));
        List<Track> tracks = release.getTracks();
        assertThrows(UnsupportedOperationException.class, () -> tracks.add(new Track("Track 2")));
    }

    // US-15: days until release must count ALL days, not just the "days" part of a Period
    @Test
    void daysUntilReleaseCountsWholeMonths() {
        LocalDate today = LocalDate.now();
        LocalDate releaseDate = today.plusMonths(1).plusDays(3);   // e.g. 14 Nov → 17 Dec
        Release ep = new EP("Test EP", releaseDate, List.of(new Track("Track 1")));

        long expected = ChronoUnit.DAYS.between(today, releaseDate);   // 33 today, not 3

        assertEquals(expected, ep.daysUntilRelease(),
                "a release 1 month and 3 days away should be " + expected + " days away");
    }

    @Test
    void testSubmitThrowsExceptionForInvalidTrackCount() {
        Release single = new Single("Test Single", LocalDate.of(2023, 1, 1), List.of());
        assertThrows(InvalidReleaseException.class, single::submit);

        Release ep = new EP("Test EP", LocalDate.of(2023, 1, 1), List.of(new Track("Track 1"), new Track("Track 2"), new Track("Track 3"), new Track("Track 4"), new Track("Track 5"), new Track("Track 6")));
        assertThrows(InvalidReleaseException.class, ep::submit);
    }

    // US-09: a valid release can be submitted
    @Test
    void validReleaseBecomesSubmitted() throws InvalidReleaseException {
        Release single = new Single("Saudade", LocalDate.now(), List.of(new Track("Saudade")));
        single.submit();
        assertEquals(ReleaseStatus.SUBMITTED, single.status());
    }

    // US-16: changing the list you passed in doesn't change the release
    @Test
    void constructorCopiesTheTrackList() {
        List<Track> original = new ArrayList<>(List.of(new Track("Track 1")));
        Release ep = new EP("Test EP", LocalDate.now(), original);
        original.add(new Track("Track 2"));
        assertEquals(1, ep.trackCount());
    }

    // US-07, US-08: each type describes itself; Album uses super.describe()
    @Test
    void eachReleaseTypeDescribesItself() {
        List<Track> one = List.of(new Track("Track 1"));
        List<Release> releases = List.of(
                new Single("S", LocalDate.now(), one),
                new EP("E", LocalDate.now(), one),
                new Album("A", LocalDate.now(), one, true));

        assertTrue(releases.get(0).describe().startsWith("Single:"));
        assertTrue(releases.get(1).describe().startsWith("EP:"));
        assertTrue(releases.get(2).describe().startsWith("Album:"));
        assertTrue(releases.get(2).describe().endsWith("Deluxe"));
    }

    @Test
    void addTracksAddsToARelease() {
        Release ep = new EP("EP", LocalDate.now().plusMonths(1), List.of(new Track("One")));
        ep.addTracks(new Track("Two"), new Track("Three"));   // varargs – US-03
        assertEquals(3, ep.trackCount());
    }
}