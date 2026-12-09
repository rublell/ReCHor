package rechor.journey;

import rechor.Bits32_24_8;
import rechor.PackedRange;
import rechor.timetable.Connections;
import rechor.timetable.TimeTable;
import rechor.timetable.Transfers;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Calcule les profils de voyages optimaux avec l'algorithme CSA (Connection Scan Algorithm).
 *
 * <p>Les connexions sont parcourues par heure de départ décroissante. Pour chacune, on construit
 * la frontière de Pareto des critères atteignables en l'empruntant, puis on la propage à la course
 * et aux gares d'où l'on peut rejoindre son arrêt de départ à pied.</p>
 *
 * <p>La charge utile d'un critère de gare encode l'index de la première connexion à emprunter
 * (24 bits) et le nombre d'arrêts intermédiaires à ne pas descendre (8 bits).</p>
 *
 * @param timeTable l'horaire utilisé
 */
public record Router(TimeTable timeTable) {
    private static final int MAX_SKIPPED_STOPS = 0xFF;

    /**
     * Construit le profil des voyages optimaux vers la gare donnée, le jour donné.
     *
     * @param date          le jour du voyage
     * @param destStationId l'index de la gare de destination
     * @return le profil contenant, pour chaque gare, la frontière de Pareto des voyages
     */
    public Profile profile(LocalDate date, int destStationId) {
        Connections connections = timeTable.connectionsFor(date);
        Transfers transfers = timeTable.transfers();
        Map<Integer, Integer> walkToDest = walkingMinutesTo(destStationId);

        Profile.Builder profile = new Profile.Builder(timeTable, date, destStationId);

        for (int connId = 0; connId < connections.size(); connId += 1) {
            int depStationId = timeTable.stationId(connections.depStopId(connId));
            int arrStationId = timeTable.stationId(connections.arrStopId(connId));
            int depMins = connections.depMins(connId);
            int arrMins = connections.arrMins(connId);
            int tripId = connections.tripId(connId);

            ParetoFront.Builder front = new ParetoFront.Builder();

            // 1. Descendre à l'arrêt d'arrivée et finir à pied.
            Integer walkMins = walkToDest.get(arrStationId);
            if (walkMins != null) front.add(arrMins + walkMins, 0, connId);

            // 2. Rester dans le véhicule.
            ParetoFront.Builder tripFront = profile.forTrip(tripId);
            if (tripFront != null) front.addAll(tripFront);

            // 3. Changer de véhicule à l'arrêt d'arrivée.
            ParetoFront.Builder arrStationFront = profile.forStation(arrStationId);
            if (arrStationFront != null) {
                final int finalConnId = connId;
                arrStationFront.forEach(criteria -> {
                    if (PackedCriteria.depMins(criteria) >= arrMins) {
                        front.add(PackedCriteria.pack(
                                PackedCriteria.arrMins(criteria),
                                PackedCriteria.changes(criteria) + 1,
                                finalConnId));
                    }
                });
            }

            if (front.isEmpty()) continue;

            if (tripFront == null) profile.setForTrip(tripId, new ParetoFront.Builder(front));
            else tripFront.addAll(front);

            ParetoFront.Builder depStationFront = profile.forStation(depStationId);
            if (depStationFront != null && depStationFront.fullyDominates(front, depMins)) continue;

            // 4. Propager aux gares d'où l'on peut rejoindre l'arrêt de départ à pied.
            int range = transfers.arrivingAt(depStationId);
            for (int t = PackedRange.startInclusive(range); t < PackedRange.endExclusive(range); t += 1) {
                int fromStationId = transfers.depStationId(t);
                int leaveMins = depMins - transfers.minutes(t);

                ParetoFront.Builder fromFront = profile.forStation(fromStationId);
                if (fromFront == null) {
                    fromFront = new ParetoFront.Builder();
                    profile.setForStation(fromStationId, fromFront);
                }

                ParetoFront.Builder target = fromFront;
                int firstConnPos = connections.tripPos(connId);
                int firstConnId = connId;
                front.forEach(criteria -> {
                    int lastConnPos = connections.tripPos(PackedCriteria.payload(criteria));
                    int skippedStops = Math.clamp(lastConnPos - firstConnPos, 0, MAX_SKIPPED_STOPS);
                    target.add(PackedCriteria.withPayload(
                            PackedCriteria.withDepMins(criteria, leaveMins),
                            Bits32_24_8.pack(firstConnId, skippedStops)));
                });
            }
        }
        return profile.build();
    }

    private Map<Integer, Integer> walkingMinutesTo(int destStationId) {
        Transfers transfers = timeTable.transfers();
        Map<Integer, Integer> minutes = new HashMap<>();
        int range = transfers.arrivingAt(destStationId);
        for (int t = PackedRange.startInclusive(range); t < PackedRange.endExclusive(range); t += 1)
            minutes.put(timeTable.stationId(transfers.depStationId(t)), transfers.minutes(t));
        return minutes;
    }
}
