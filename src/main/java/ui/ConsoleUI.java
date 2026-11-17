package ui;

import model.*;
import service.Catalogue;
import service.TracklistFormatter;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private static final String MENU = """
        === Music Release Manager ===
        1. List catalogue
        2. Add track
        3. Search tracks (title / language / language + genre)
        4. Filter & sort tracks
        5. Create release (Single / EP / Album)
        6. Add tracks to a release
        7. Show tracklist & summary
        8. Submit release
        9. Show distribution fees
        10. Classify tempo (BPM)
        11. Export catalogue (CSV)
        0. Exit
        """;

    private Scanner in;
    private Catalogue catalogue;

    public void run() {
        in = new Scanner(System.in);
        catalogue = new Catalogue();
        seed();  // populate catalogue with sample data
        boolean running = true;
        while (running) {
            System.out.println(MENU);
            int choice = readChoice();
            switch (choice) {
                case 1:
                    listCatalogue();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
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

    public void listCatalogue() {
        System.out.println("\n--- Tracks ---");
        if (catalogue.getTracks().isEmpty()) {
            System.out.println("(no tracks)");
        }

        for (Track track : catalogue.getTracks()) {
            System.out.printf("%-25s %5s  %-2s  %-10s %3d bpm  %s%n",
                    track.title(), TracklistFormatter.mmss(track.length()), track.language(), track.genre(), track.bpm(), formatIsrc(track.isrc()));
        }

        System.out.println("\n--- Releases ---");
        for (Release release : catalogue.getReleases()) {
            System.out.println(release.describe());   // each type prints itself differently (US-07)
        }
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
