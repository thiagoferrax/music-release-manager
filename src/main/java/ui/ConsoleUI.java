package ui;

import model.*;
import service.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class ConsoleUI {
    private Scanner in;
    private Catalogue catalogue;

    public void run() {
        in = new Scanner(System.in);
        catalogue = new Catalogue();
        seed();  // populate catalogue with sample data
        Menu menu = buildMenu();
        boolean running = true;
        while (running) {
            menu.print();
            int choice = readChoice();
            running = menu.run(choice);
        }
    }

    private Menu buildMenu() {
        return MenuBuilder.newBuilder()
                .addMenuTitle("=== Music Release Manager ===")
                .addItem(1, "List catalogue", this::listCatalogue)
                .addItem(2, "Add track", this::addTrack)
                .addItem(3, "Search tracks (title / language / language + genre)", this::searchTracks)
                .addItem(4, "Filter & sort tracks", this::filterAndSortTracks)
                .addItem(5, "Create release (Single / EP / Album)", this::createRelease)
                .addItem(6, "Add tracks to a release", this::addTracksToRelease)
                .addItem(7, "Show tracklist & summary", this::showTracklistAndSummary)
                .addItem(8, "Submit release", this::submitRelease)
                .addItem(9, "Show distribution fees", this::showDistributionFees)
                .addItem(10, "Classify tempo (BPM)", this::classifyTempo)
                .addItem(11, "Export catalogue (CSV)", this::exportCatalogue)
                .addExitItem(0, "Exit")
                .build();
    }

    private void classifyTempo() {                                   // US-27
        int bpm = readInt("BPM: ");
        System.out.println(bpm + " BPM → " + TempoClassifier.classifyTempo(bpm));
    }

    private void showDistributionFees() {                            // US-24
        for (Release r : catalogue.getReleases())
            System.out.printf("%-55s €%.2f%n", r.describe(), FeeCalculator.feeFor(r));
    }

    private void exportCatalogue() {                                 // US-17–19
        System.out.println(Exportable.header());
        catalogue.getTracks().forEach(t -> System.out.println(t.toCsv()));
    }

    private void submitRelease() {
        chooseRelease().ifPresentOrElse(r -> {
            try {
                ReleaseValidator.validateRelease(r);   // rule per type
                r.submit();                            // checks max tracks, sets SUBMITTED
                System.out.println("Submitted: " + r.describe());
            } catch (InvalidReleaseException e) {      // checked – must be caught
                System.out.println("Cannot submit: " + e.getMessage());
            } catch (IllegalStateException e) {        // already submitted
                System.out.println(e.getMessage());
            }
        }, () -> System.out.println("No such release."));
    }

    private void showTracklistAndSummary() {
        chooseRelease().ifPresent(r -> {
            System.out.println("\n--- Tracklist ---");
            System.out.println(TracklistFormatter.formatTracklist(r));
            System.out.println("\n--- Summary ---");
            System.out.println(TracklistFormatter.summary(r));
            System.out.println();
        });
    }

    private void addTracksToRelease() {
        chooseRelease().ifPresent(r -> {
            System.out.println("Enter track numbers to add to release (comma-separated):");
            catalogue.getTracks().forEach(t -> System.out.printf("%d. %s%n", catalogue.getTracks().indexOf(t) + 1, t.title()));
            String input = readLine("Track numbers: ");
            String[] parts = input.split(",");
            for (String part : parts) {
                try {
                    int trackNumber = Integer.parseInt(part.trim());
                    if (trackNumber >= 1 && trackNumber <= catalogue.getTracks().size()) {
                        Track trackToAdd = catalogue.getTracks().get(trackNumber - 1);
                        r.addTracks(trackToAdd);
                        System.out.println("Added: " + trackToAdd.title() + " to release: " + r.describe());
                    } else {
                        System.out.println("Invalid track number: " + trackNumber);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input: " + part.trim());
                } catch (IllegalStateException e) {        // already submitted
                    System.out.println(e.getMessage());
                }
            }
        });
    }

    private void createRelease() {
        String title = readLine("Title: ");
        LocalDate date = readDate();

        try {
            Release r = switch (readInt("Type 1. Single 2. EP 3. Album: ")) {
                case 1 -> new Single(title, date, List.of());
                case 2 -> new EP(title, date, List.of());
                case 3 -> new Album(title, date, List.of());
                default -> { System.out.println("Unknown type."); yield null; }
            };

            if (r == null) return;
            catalogue.addRelease(r);
            System.out.println("Created: " + r.describe());
        } catch (IllegalArgumentException e) {      // unchecked – US-10
            System.out.println("Cannot create release: " + e.getMessage());
        }
    }

    private LocalDate readDate() {
        while (true) {
            try {
                return LocalDate.parse(readLine("Release date (YYYY-MM-DD): "));
            } catch (DateTimeParseException e) {        // unchecked – US-10
                System.out.println("Please use the format YYYY-MM-DD.");
            }
        }
    }

    private void filterAndSortTracks() {
        Language lang = readLanguage();
        int maxSeconds = readInt("Max length in seconds: ");
        catalogue.filter(TrackFilters.byLanguage(lang).and(TrackFilters.maxLength(Duration.ofSeconds(maxSeconds))))
                .stream()
                .sorted(Comparator.comparing(Track::title))
                .forEach(this::printTrack);
    }

    private void printTrack(Track track) {
        System.out.printf("%-25s %5s  %-2s  %-10s %3d bpm  %s%n",
                track.title(), TracklistFormatter.mmss(track.length()), track.language(), track.genre(), track.bpm(), formatIsrc(track.isrc()));
    }

    private void searchTracks() {
            System.out.println("Search by: 1. Title  2. Language  3. Language + Genre");
            int choice = readInt("Choice: ");
            switch (choice) {
                case 1 -> {
                    String title = readLine("Title: ");
                    catalogue.find(title).ifPresentOrElse(
                            this::printTrack,
                            () -> System.out.println("No track found with title: " + title));
                    System.out.println();
                }
                case 2 -> {
                    Language language = readLanguage();
                    List<Track> tracksByLanguage = catalogue.find(language);
                    if (tracksByLanguage.isEmpty()) {
                        System.out.println("No tracks found for language: " + language);
                    } else {
                        tracksByLanguage.forEach(this::printTrack);
                    }
                    System.out.println();
                }
                case 3 -> {
                    Language language = readLanguage();
                    Genre genre = readGenre();
                    List<Track> tracksByLanguageAndGenre = catalogue.find(language, genre);
                    if (tracksByLanguageAndGenre.isEmpty()) {
                        System.out.println("No tracks found for language: " + language + " and genre: " + genre);
                    } else {
                        tracksByLanguageAndGenre.forEach(this::printTrack);
                    }
                    System.out.println();
                }
               default -> System.out.println("Invalid option.");
            }
    }

    private void addTrack() {
        System.out.println("Give a name, length (mm:ss), language, genre, BPM and ISRC code for the track.");
        String title = readLine("Title: ");
        Duration length = readLength();
        Language language = readLanguage();
        Genre genre = readGenre();
        int bpm = readInt("BPM: ");
        String isrcInput = readLine("ISRC (or leave blank): ");

        try {
            Isrc isrc = isrcInput.isBlank() ? null : Isrc.of(isrcInput);
            Track track = new Track(title, length, language, genre, bpm, isrc);
            catalogue.addTrack(track);
            System.out.println("Added: " + track.title());
        } catch (IllegalArgumentException e) {      // US-10
            System.out.println("Cannot add track: " + e.getMessage());
        }
    }

    private Duration readLength() {
        while (true) {
            try {
                return Duration.parse("PT" + readLine("Length (m:ss): ").replace(":", "M") + "S");
            } catch (DateTimeParseException e) {        // unchecked – US-10
                System.out.println("Please use m:ss, e.g. 3:42.");
            }
        }
    }

    private void seed() {
        // --- Portuguese (MPB) ---
        Track entreMares  = new Track("Entre Marés",   Duration.ofSeconds(214), Language.PT, Genre.MPB,  96, Isrc.of("BRTFV2600001"));
        Track jasmim      = new Track("Jasmim",        Duration.ofSeconds(238), Language.PT, Genre.MPB,  68, Isrc.of("BRTFV2600002"));
        Track imaturoAmor = new Track("Imaturo Amor",  Duration.ofSeconds(226), Language.PT, Genre.MPB,  80, Isrc.of("BRTFV2600003"));
        Track casaDeIndio = new Track("Casa de Índio", Duration.ofSeconds(201), Language.PT, Genre.MPB, 104, null); // releases 20 Nov – no ISRC yet
        Track parisParisPt = new Track("Paris, Paris", Duration.ofSeconds(232), Language.PT, Genre.MPB, 112, Isrc.of("BRTFV2600008"));
        Track cachoeirasPt = new Track("Cachoeiras",   Duration.ofSeconds(219), Language.PT, Genre.MPB,  88, Isrc.of("BRTFV2600009"));

        // --- French ---
        Track parisParisFr = new Track("Paris, Paris", Duration.ofSeconds(232), Language.FR, Genre.POP, 112, Isrc.of("FRTFV2600004"));

        // --- Spanish ---
        Track parisParisEs = new Track("París, París", Duration.ofSeconds(232), Language.ES, Genre.POP, 112, Isrc.of("ESTFV2600005"));
        Track entreMareas  = new Track("Entre Mareas", Duration.ofSeconds(214), Language.ES, Genre.MPB,  96, Isrc.of("ESTFV2600006"));

        // --- English ---
        Track waterfalls  = new Track("Waterfalls",  Duration.ofSeconds(280), Language.EN, Genre.POP, 88, Isrc.of("IETFV2600007"));
        Track cocoon      = new Track("Cocoon",      Duration.ofSeconds(275), Language.EN, Genre.POP, 90, Isrc.of("IETFV2600010"));
        Track tree        = new Track("Tree",        Duration.ofSeconds(280), Language.EN, Genre.POP, 84, Isrc.of("IETFV2600011"));
        Track candlelight = new Track("Candlelight", Duration.ofSeconds(220), Language.EN, Genre.POP, 76, Isrc.of("IETFV2600012"));

        List.of(entreMares, jasmim, imaturoAmor, casaDeIndio, parisParisPt, cachoeirasPt,
                        parisParisFr, parisParisEs, entreMareas,
                        waterfalls, cocoon, tree, candlelight)
                .forEach(catalogue::addTrack);

        // Singles – the real OFFstep schedule
        catalogue.addRelease(new Single("Entre Marés",   LocalDate.of(2026, 11, 6),  List.of(entreMares)));
        catalogue.addRelease(new Single("Casa de Índio", LocalDate.of(2026, 11, 20), List.of(casaDeIndio)));

        // EP – one song across languages
        catalogue.addRelease(new EP("Paris, Paris", LocalDate.now().plusWeeks(6),
                List.of(parisParisFr, parisParisEs)));

        // Album – the Portuguese record
        catalogue.addRelease(new Album("Entre Marés", LocalDate.now().plusMonths(3),
                List.of(entreMares, jasmim, imaturoAmor, casaDeIndio, parisParisPt, cachoeirasPt)));

        // Deliberately invalid (2 tracks on a Single): submitting it in the demo shows InvalidReleaseException (US-09, US-25)
        catalogue.addRelease(new Single("Waterfalls", LocalDate.now().plusWeeks(3),
                List.of(waterfalls, cachoeirasPt)));
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {          // unchecked – US-10
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private Language readLanguage() {
        while (true) {
            try {
                return Language.valueOf(readLine("Language "+ Arrays.toString(Language.values())+": ").toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Unknown language.");
            }
        }
    }

    private Genre readGenre() {
        while (true) {
            try {
                return Genre.valueOf(readLine("Genre " + Arrays.toString(Genre.values()) + ": ").toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Unknown genre.");
            }
        }
    }

    private Optional<Release> chooseRelease() {
        List<Release> releases = catalogue.getReleases();
        for (int i = 0; i < releases.size(); i++)
            System.out.printf("%d. %s%n", i + 1, releases.get(i).describe());
        int n = readInt("Release number: ");
        return (n >= 1 && n <= releases.size()) ? Optional.of(releases.get(n - 1)) : Optional.empty();
    }

    public void listCatalogue() {
        System.out.println("\n--- Tracks ---");
        if (catalogue.getTracks().isEmpty()) {
            System.out.println("(no tracks)");
        }

        catalogue.getReleases().forEach(r -> System.out.println(r.describe()));   // US-07: each type describes itself

        System.out.println("\n--- Releases ---");
        catalogue.getReleases().forEach(Release::describe);   // each type prints itself differently (US-07)
        System.out.println();
    }

    private String formatIsrc(Isrc isrc) {
        return isrc != null ? isrc.toString() : "-";
    }

    private int readChoice () {
        System.out.println("Enter your choice: ");
        try {
            String line = in.nextLine().trim();
            return line.isEmpty() ? -1 : Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
