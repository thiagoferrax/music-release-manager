package model;

import java.time.LocalDate;
import java.util.List;

public final class EP extends Release {
    public EP(String title, LocalDate releaseDate, List<Track> tracks) {
        super(title, releaseDate, tracks);
    }

    @Override
    public int maxTracks() {
        return 5;
    }

    @Override
    public String describe() {
        return "EP: " + super.describe();
    }
}
