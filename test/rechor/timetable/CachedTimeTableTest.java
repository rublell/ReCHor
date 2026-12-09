package rechor.timetable;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class CachedTimeTableTest {
    private static final LocalDate MONDAY = LocalDate.of(2025, 5, 5);
    private static final LocalDate TUESDAY = LocalDate.of(2025, 5, 6);

    /** Horaire factice qui crée un nouvel objet à chaque appel et compte les appels. */
    private static final class CountingTimeTable implements TimeTable {
        final Map<String, Integer> calls = new HashMap<>();

        private <T> T fresh(Class<T> type, String key) {
            calls.merge(key, 1, Integer::sum);
            return type.cast(Proxy.newProxyInstance(
                    type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> null));
        }

        @Override public Stations stations() { return fresh(Stations.class, "stations"); }
        @Override public StationAliases stationAliases() { return fresh(StationAliases.class, "aliases"); }
        @Override public Platforms platforms() { return fresh(Platforms.class, "platforms"); }
        @Override public Routes routes() { return fresh(Routes.class, "routes"); }
        @Override public Transfers transfers() { return fresh(Transfers.class, "transfers"); }
        @Override public Trips tripsFor(LocalDate date) { return fresh(Trips.class, "trips " + date); }
        @Override public Connections connectionsFor(LocalDate date) { return fresh(Connections.class, "connections " + date); }
    }

    @Test
    void sameDateIsLoadedOnlyOnce() {
        CountingTimeTable underlying = new CountingTimeTable();
        CachedTimeTable cached = new CachedTimeTable(underlying);

        assertSame(cached.tripsFor(MONDAY), cached.tripsFor(MONDAY));
        assertSame(cached.connectionsFor(MONDAY), cached.connectionsFor(MONDAY));
        assertEquals(1, underlying.calls.get("trips " + MONDAY));
        assertEquals(1, underlying.calls.get("connections " + MONDAY));
    }

    @Test
    void tripsAndConnectionsAreCachedIndependently() {
        CountingTimeTable underlying = new CountingTimeTable();
        CachedTimeTable cached = new CachedTimeTable(underlying);

        cached.tripsFor(MONDAY);
        cached.connectionsFor(TUESDAY);
        cached.tripsFor(TUESDAY);

        assertEquals(1, underlying.calls.get("trips " + TUESDAY),
                "les courses du mardi doivent être chargées, pas celles du lundi");
    }
}
