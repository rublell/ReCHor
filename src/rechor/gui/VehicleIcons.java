package rechor.gui;

import javafx.scene.image.Image;
import rechor.journey.Vehicle;

import java.util.EnumMap;
import java.util.Map;

/**
 * Icônes des véhicules, chargées une seule fois puis partagées.
 */
public final class VehicleIcons {
    private static final Map<Vehicle, Image> CACHE = new EnumMap<>(Vehicle.class);

    private VehicleIcons() {}

    /** Retourne l'icône du véhicule donné (toujours la même instance). */
    public static Image iconFor(Vehicle vehicle) {
        return CACHE.computeIfAbsent(vehicle, v -> new Image(v.name() + ".png"));
    }
}
