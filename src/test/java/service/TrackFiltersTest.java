package service;

import model.Genre;
import model.Isrc;
import model.Language;
import model.Track;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrackFiltersTest {

    private final List<Track> tracks = List.of(
            new Track("Song A", Duration.ofSeconds(100), Language.EN, Genre.ELECTRONIC, 400, Isrc.of("USRC19912345")),
            new Track("Song B", Duration.ofSeconds(200), Language.PT, Genre.ROCK, 300, Isrc.of("BRRC29967890")),
            new Track("Song C", Duration.ofSeconds(300), Language.EN, Genre.POP, 200, Isrc.of("USRC39954321"))
    );

    @Test
    void byLanguageKeepsOnlyThatLanguage() {
        List<Track> englishTracks = tracks.stream()
                .filter(TrackFilters.byLanguage(Language.EN))
                .toList();

        assertEquals(2, englishTracks.size());
        assertEquals("Song A", englishTracks.get(0).title());
        assertEquals("Song C", englishTracks.get(1).title());
    }

    @Test
    void byGenreKeepsOnlyThatGenre() {
        List<Track> electronicTracks = tracks.stream()
                .filter(TrackFilters.byGenre(Genre.ELECTRONIC))
                .toList();

        assertEquals(1, electronicTracks.size());
        assertEquals("Song A", electronicTracks.get(0).title());
    }

    @Test
    void byDurationKeepsOnlyTracksUpToMaxLength() {
        List<Track> shortTracks = tracks.stream()
                .filter(TrackFilters.maxLength(Duration.ofSeconds(200)))
                .toList();

        assertEquals(2, shortTracks.size());
        assertEquals("Song A", shortTracks.get(0).title());
        assertEquals("Song B", shortTracks.get(1).title());
    }

    @Test
    void byDurationAndLanguage() {
        List<Track> shortEnglishTracks = tracks.stream()
                .filter(TrackFilters.byLanguage(Language.EN).and(TrackFilters.maxLength(Duration.ofSeconds(200))))
                .toList();

        assertEquals(1, shortEnglishTracks.size());
        assertEquals("Song A", shortEnglishTracks.get(0).title());
    }
}