package model;

import java.time.LocalDate;
import java.util.List;

public final class Single extends Release {
    public Single(String title, LocalDate releaseDate, List<Track> tracks) {
        super(title, releaseDate, tracks);
    }

    @Override
    public int maxTracks() {
        return 1;
    }

    @Override
    public String describe() {
        return "Single: " + super.describe();
    }
}
