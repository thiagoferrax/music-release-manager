package service;

import model.*;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ReleaseValidatorTest {
    private static final LocalDate NEXT_MONTH = LocalDate.now().plusMonths(1);

    /** Builds n distinct 3-minute tracks: "Track 1" … "Track n". */
    private static List<Track> tracks(int n) {
        return IntStream.rangeClosed(1, n)
                .mapToObj(i -> new Track("Track " + i, Duration.ofMinutes(3), Language.PT))
                .toList();
    }

    @Test
    void acceptsValidReleaseOfEachType() {
        assertDoesNotThrow(() -> ReleaseValidator.validateRelease(new Single("Single", NEXT_MONTH, tracks(1))));
        assertDoesNotThrow(() -> ReleaseValidator.validateRelease(new EP("EP", NEXT_MONTH, tracks(2))));
        assertDoesNotThrow(() -> ReleaseValidator.validateRelease(new Album("Album", NEXT_MONTH, tracks(6))));
    }

    @Test
    void rejectsSingleWithoutExactlyOneTrack() {
        assertThrows(InvalidReleaseException.class,
                () -> ReleaseValidator.validateRelease(new Single("Empty", NEXT_MONTH, tracks(0))));
    }

    @Test
    void rejectsEpWithFewerThanTwoTracks() {
        assertThrows(InvalidReleaseException.class,
                () -> ReleaseValidator.validateRelease(new EP("Short EP", NEXT_MONTH, tracks(1))));
    }

    @Test
    void rejectsAlbumWithFewerThanSixTracks() {
        assertThrows(InvalidReleaseException.class,
                () -> ReleaseValidator.validateRelease(new Album("Short Album", NEXT_MONTH, tracks(5))));
    }

    @Test
    void errorMessageNamesTheReleaseAndTheRule() {
        var ex = assertThrows(InvalidReleaseException.class,
                () -> ReleaseValidator.validateRelease(new Album("Short Album", NEXT_MONTH, tracks(5))));

        assertTrue(ex.getMessage().startsWith("Album: Short Album"));
        assertTrue(ex.getMessage().contains("at least 6 tracks"));
    }
}