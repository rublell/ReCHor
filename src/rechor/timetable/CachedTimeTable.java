package rechor.timetable;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Horaire qui délègue à un horaire sous-jacent en mettant en cache les données dépendant de la
 * date (courses et connexions) du dernier jour demandé.
 */
public final class CachedTimeTable implements TimeTable {
    private final TimeTable underlying;

    private LocalDate tripsDate;
    private Trips trips;
    private LocalDate connectionsDate;
    private Connections connections;

    /**
     * Construit un horaire mis en cache déléguant à l'horaire donné.
     *
     * @param underlying l'horaire sous-jacent
     * @throws NullPointerException si {@code underlying} est nul
     */
    public CachedTimeTable(TimeTable underlying) {
        this.underlying = Objects.requireNonNull(underlying);
    }

    @Override
    public Stations stations() {
        return underlying.stations();
    }

    @Override
    public StationAliases stationAliases() {
        return underlying.stationAliases();
    }

    @Override
    public Platforms platforms() {
        return underlying.platforms();
    }

    @Override
    public Routes routes() {
        return underlying.routes();
    }

    @Override
    public Transfers transfers() {
        return underlying.transfers();
    }

    @Override
    public Trips tripsFor(LocalDate date) {
        if (!date.equals(tripsDate)) {
            trips = underlying.tripsFor(date);
            tripsDate = date;
        }
        return trips;
    }

    @Override
    public Connections connectionsFor(LocalDate date) {
        if (!date.equals(connectionsDate)) {
            connections = underlying.connectionsFor(date);
            connectionsDate = date;
        }
        return connections;
    }
}
