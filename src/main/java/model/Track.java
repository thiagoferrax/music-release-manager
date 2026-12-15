package model;

import java.time.Duration;
import java.util.Objects;

/**
 * US-20 records.
 * As an artist, I can create a track with just a title (sensible defaults) or with full details, so quick entry and
 * full entry both work.
 */
public record Track(String title, Duration length, Language language,
                    Genre genre, int bpm, Isrc isrc) implements CatalogueItem {

    // US-01 this() vs this.
    public Track(String title) {
        this(title, Duration.ZERO, Language.PT, Genre.POP, 0, null);
    }

    public Track(String title, Duration length, Language language) {
        this(title, length, language, Genre.POP, 0, null);
    }

    public Track(String title, Duration length, Language language, Genre genre, int bpm, Isrc isrc) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title is required");
        if (bpm < 0) throw new IllegalArgumentException("BPM cannot be negative");
        this.title = title.strip();
        this.length = Objects.requireNonNull(length, "length");
        this.language = Objects.requireNonNull(language, "language");
        this.genre = Objects.requireNonNull(genre, "genre");
        this.bpm = bpm;
        this.isrc = isrc; // may be null until an ISRC is assigned
    }

    @Override
    public String exportLine() {
        return String.join(",",
                Exportable.csv(title),
                String.valueOf(length.toSeconds()),
                language.name(),
                genre.name(),
                String.valueOf(bpm),
                isrc == null ? "" : isrc.code());
    }
}
