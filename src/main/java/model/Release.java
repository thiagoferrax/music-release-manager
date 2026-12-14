package model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

// US-26 sealed
public sealed abstract class Release implements CatalogueItem permits Single, EP, Album {
    // US-05 encapsulation
    private final String title;
    private final LocalDate releaseDate;
    private ReleaseStatus status;
    private final List<Track> tracks;

    // US-16 defensive copying
    protected Release(String title, LocalDate releaseDate, List<Track> tracks) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("Title is required");
        if (releaseDate == null) throw new IllegalArgumentException("Release date is required");
        if(tracks == null) throw new IllegalArgumentException("Tracks list cannot be null");
        this.title = title.strip();
        this.releaseDate = releaseDate;
        this.tracks = new ArrayList<>(tracks);   // US-16: mutable private copy – we add to it later
        this.status = ReleaseStatus.DRAFT; // Default status
    }

    public List<Track> getTracks() {
        return List.copyOf(this.tracks);
    }

    // US-03 varargs
    public void addTracks(Track... newTracks) {
        if (newTracks == null || newTracks.length == 0) {
            throw new IllegalArgumentException("Tracks cannot be null or empty");
        }
        this.tracks.addAll(List.of(newTracks));
    }

    public LocalDate releaseDate() {
        return this.releaseDate;
    }

    public ReleaseStatus status() {
        return this.status;
    }

    public int trackCount() {
        return this.tracks.size();
    }

    public Duration totalLength() {
        return this.tracks.stream()
                .map(Track::length)
                .reduce(Duration.ZERO, Duration::plus);
    }

    // US-15 Date API
    public long daysUntilRelease() {
        return ChronoUnit.DAYS.between(LocalDate.now(), releaseDate);
    }

    public abstract int maxTracks();

    public void submit() throws InvalidReleaseException {
        if(trackCount() == 0 || trackCount() > maxTracks()) {
            throw new InvalidReleaseException(describe() + " needs 1–" + maxTracks() + " tracks");
        }

        if (this.status != ReleaseStatus.DRAFT) {
            throw new IllegalStateException("Release can only be submitted from DRAFT status");
        }
        this.status = ReleaseStatus.SUBMITTED;
    }

    public String describe() {
        return this.title + " (" + trackCount() + (trackCount() == 1 ? " track, " : " tracks, ") + this.releaseDate + ")";
    }

    @Override
    public String exportLine() {
            return String.join(",",
                    getClass().getSimpleName(),
                    Exportable.csv(title),
                    releaseDate.toString(),
                    status.name(),
                    String.valueOf(trackCount()),
                    String.valueOf(totalLength().toSeconds()));
    }

    @Override
    public String title() { return title; }
}
