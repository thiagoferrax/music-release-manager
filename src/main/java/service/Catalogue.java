package service;

import model.Genre;
import model.Language;
import model.Release;
import model.Track;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class Catalogue {
    private final List<Track> tracks;
    private final List<Release> releases;

    public Catalogue() {
        this.tracks = new java.util.ArrayList<>();
        this.releases = new java.util.ArrayList<>();
    }

    public void addTrack(Track track) {
        tracks.add(track);
    }

    public boolean removeTrack(String title) {
        return tracks.removeIf(track -> track.title().equals(title));
    }

    public void addRelease(Release release) {
        releases.add(release);
    }

    public Optional<Track> find(String title) {
        return tracks.stream()
                .filter(track -> track.title().equals(title))
                .findFirst();
    }

    public List<Track> find(Language language) {
        return tracks.stream()
                .filter(track -> track.language()!= null && track.language().equals(language))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Track> find(Language language, Genre genre) {
        return tracks.stream()
                .filter(track -> track.language() != null && track.language().equals(language))
                .filter(track -> track.genre() != null && track.genre().equals(genre))
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Track> filter(Predicate<Track> predicate) {
        return tracks.stream()
                .filter(predicate)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Track> sorted(java.util.Comparator<Track> comparator) {
        return tracks.stream()
                .sorted(comparator)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Release> getReleases() {
        return List.copyOf(releases);
    }

    public List<Track> getTracks() {
        return List.copyOf(tracks);
    }
}

