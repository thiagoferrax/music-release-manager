package model;

import java.time.LocalDate;
import java.util.List;

public final class Album extends Release {
    private final boolean deluxe;

    public Album(String title, LocalDate releaseDate, List<Track> tracks) {
        this(title, releaseDate, tracks, false);
    }

    // US-08 super() vs super.
    public Album(String title, LocalDate releaseDate, List<Track> tracks, boolean deluxe) {
        super(title, releaseDate, tracks);
        this.deluxe = deluxe;
    }

    @Override
    public int maxTracks() {
        return 12;
    }

    @Override
    public String describe() {
        return "Album: " + super.describe() + (deluxe ? " · Deluxe" : "");
    }
}
