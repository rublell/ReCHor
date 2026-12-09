package rechor.integration;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import rechor.journey.Journey;
import rechor.journey.JourneyExtractor;
import rechor.journey.Profile;
import rechor.journey.Router;
import rechor.timetable.CachedTimeTable;
import rechor.timetable.Stations;
import rechor.timetable.TimeTable;
import rechor.timetable.mapped.FileTimeTable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Test de bout en bout sur l'horaire réel (téléchargé avec {@code scripts/fetch-timetable.sh}).
 * Ignoré si l'horaire n'est pas présent.
 */
class RouterIntegrationTest {
    private static final Path TIMETABLE = Path.of("timetables/timetable-05-05");
    private static final LocalDate DATE = LocalDate.of(2025, 5, 6);
    private static final String FROM = "Ecublens VD, EPFL";
    private static final String TO = "Gruyères";

    private static List<Journey> journeys;

    @BeforeAll
    static void computeJourneys() throws IOException {
        assumeTrue(Files.isDirectory(TIMETABLE), "horaire absent : lancer scripts/fetch-timetable.sh");

        TimeTable timeTable = new CachedTimeTable(FileTimeTable.in(TIMETABLE));
        Stations stations = timeTable.stations();
        Profile profile = new Router(timeTable).profile(DATE, stationId(stations, TO));
        journeys = JourneyExtractor.journeys(profile, stationId(stations, FROM));
    }

    @Test
    void journeysExistAndConnectTheRequestedStations() {
        assertFalse(journeys.isEmpty());
        for (Journey journey : journeys) {
            assertEquals(FROM, journey.depStop().name());
            assertEquals(TO, journey.arrStop().name());
            assertTrue(journey.depTime().isBefore(journey.arrTime()));
            assertFalse(journey.depTime().toLocalDate().isBefore(DATE));
        }
    }

    @Test
    void journeysAreSortedByDepartureThenArrival() {
        for (int i = 1; i < journeys.size(); i += 1) {
            Journey previous = journeys.get(i - 1);
            Journey current = journeys.get(i);
            assertFalse(current.depTime().isBefore(previous.depTime()));
            if (current.depTime().equals(previous.depTime()))
                assertFalse(current.arrTime().isBefore(previous.arrTime()));
        }
    }

    @Test
    void noJourneyIsDominatedByAnother() {
        for (Journey a : journeys) {
            for (Journey b : journeys) {
                if (a == b) continue;
                boolean bAtLeastAsGood = !b.depTime().isBefore(a.depTime())
                        && !b.arrTime().isAfter(a.arrTime())
                        && changes(b) <= changes(a);
                boolean bStrictlyBetter = b.depTime().isAfter(a.depTime())
                        || b.arrTime().isBefore(a.arrTime())
                        || changes(b) < changes(a);
                assertFalse(bAtLeastAsGood && bStrictlyBetter, () -> a + " est dominé par " + b);
            }
        }
    }

    private static long changes(Journey journey) {
        long transportLegs = journey.legs().stream()
                .filter(leg -> leg instanceof Journey.Leg.Transport)
                .count();
        return Math.max(0, transportLegs - 1);
    }

    private static int stationId(Stations stations, String name) {
        for (int i = 0; i < stations.size(); i += 1)
            if (stations.name(i).equals(name)) return i;
        throw new NoSuchElementException(name);
    }
}
