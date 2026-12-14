package service;

import model.Genre;
import model.Language;
import model.Release;
import model.Track;

import java.util.*;
import java.util.function.Predicate;

public class Catalogue {
    // US-14 List/ArrayList
    private final List<Track> tracks;
    private final List<Release> releases;

    public Catalogue() {
        this.tracks = new ArrayList<>();
        this.releases = new ArrayList<>();
    }

    public void addTrack(Track track) {
        tracks.add(track);
    }

    public boolean removeTrack(String title) {
        return tracks.removeIf(track -> track.title().equalsIgnoreCase(title));
    }

    public void addRelease(Release release) {
        releases.add(release);
    }

    // US-02 overloading
    public Optional<Track> find(String title) {
        return tracks.stream()
                .filter(track -> track.title().toLowerCase().contains(title.toLowerCase()))
                .findFirst();
    }

    // US-02 overloading
    public List<Track> find(Language language) {
        return tracks.stream()
                .filter(TrackFilters.byLanguage(language))
                .collect(java.util.stream.Collectors.toList());
    }

    // US-02 overloading
    public List<Track> find(Language language, Genre genre) {
        return tracks.stream()
                .filter(TrackFilters.byLanguage(language).and(TrackFilters.byGenre(genre)))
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

    // US-12 arrays
    // US-23 method references
    public Release[] latest() {
        Comparator<Release> comparator = Comparator.comparing(Release::releaseDate).reversed();
        Release[] sorted = releases.stream()
                .sorted(comparator)
                .toArray(Release[]::new);
        return Arrays.copyOf(sorted, Math.min(5, sorted.length));
    }
}

