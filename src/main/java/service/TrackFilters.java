package service;

import model.Genre;
import model.Language;
import model.Track;

import java.time.Duration;
import java.util.function.Predicate;

// US-22 Predicate lambdas
public final class TrackFilters {
    private TrackFilters() {
    }
    public static Predicate<Track> byLanguage(Language lang) { return t -> t.language() == lang; }
    public static Predicate<Track> byGenre(Genre genre)      { return t -> t.genre() == genre; }
    public static Predicate<Track> maxLength(Duration max)   { return t -> t.length().compareTo(max) <= 0; }
}
