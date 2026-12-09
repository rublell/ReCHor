package rechor.journey;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JourneyGeoJsonConverterTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2025, 5, 6, 8, 0);

    @Test
    void lineStringFollowsEveryStopWithoutDuplicates() {
        Stop epfl = new Stop("Ecublens VD, EPFL", "", 6.5657949, 46.5225390);
        Stop bassenges = new Stop("Ecublens VD, Bassenges", "", 6.5596713, 46.5240617);
        Stop renensM1 = new Stop("Renens VD, gare (M1)", "", 6.5788513, 46.5371018);
        Stop renensGare = new Stop("Renens VD", "1", 6.5788513, 46.5371018);

        Journey.Leg metro = new Journey.Leg.Transport(
                epfl, T0, renensM1, T0.plusMinutes(10),
                List.of(new Journey.Leg.IntermediateStop(bassenges, T0.plusMinutes(2), T0.plusMinutes(3))),
                Vehicle.METRO, "M1", "Renens VD, gare");
        Journey.Leg walk = new Journey.Leg.Foot(renensM1, T0.plusMinutes(10), renensGare, T0.plusMinutes(13));

        String geoJson = JourneyGeoJsonConverter.toGeoJson(new Journey(List.of(metro, walk)));

        assertEquals("{\"type\":\"LineString\",\"coordinates\":"
                        + "[[6.56579,46.52254],[6.55967,46.52406],[6.57885,46.5371]]}",
                geoJson);
    }
}
