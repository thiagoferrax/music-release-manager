package model;

import java.time.Duration;

public class Track implements CatalogueItem {
    private final String title;
    private Duration duration; // Duration in seconds
    private Language language;
    private Genre genre;
    private int bpm;
    private Isrc isrc;

    public Track(String title) {
        this.title = title;
    }

    public Track(String title, Duration length, Language language) {
        this.title = title;
        this.duration = length;
        this.language = language;
    }

    @Override
    public String title() {
        return this.title;
    }

    public Duration getDuration() {
        return this.duration;
    }

    public Language language() {
        return this.language;
    }

    public Genre genre() {
        return this.genre;
    }

    public int bpm() {
        return this.bpm;
    }

    public Isrc isrc() {
        return this.isrc;
    }

    @Override
    public String toString() {
        return "Track{" +
                "title='" + title + '\'' +
                ", duration=" + duration +
                ", language=" + language +
                ", genre=" + genre +
                ", bpm=" + bpm +
                ", isrc=" + isrc +
                '}';
    }

    @Override
    public String exportLine() {
        return String.join(",",
                Exportable.csv(title),
                String.valueOf(duration.toSeconds()),          // Duration → 214
                language.name(),                               // PT
                genre.name(),                                  // MPB
                String.valueOf(bpm),                           // 96
                isrc == null ? "" : isrc.code());              // empty when not assigned yet
    }
}
