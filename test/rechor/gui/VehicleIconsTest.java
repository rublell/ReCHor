package rechor.gui;

import javafx.application.Platform;
import javafx.scene.image.Image;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import rechor.journey.Vehicle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class VehicleIconsTest {

    @BeforeAll
    static void startJavaFx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException alreadyStarted) {
            // Le toolkit JavaFX est déjà démarré.
        } catch (UnsupportedOperationException noDisplay) {
            Assumptions.abort("aucun écran disponible pour JavaFX");
        }
    }

    @Test
    void iconForReturnsOneCachedImagePerVehicle() {
        for (Vehicle vehicle : Vehicle.values()) {
            Image icon = VehicleIcons.iconFor(vehicle);
            assertNotNull(icon, "icône manquante pour " + vehicle);
            assertFalse(icon.isError(), "icône illisible pour " + vehicle);
            assertSame(icon, VehicleIcons.iconFor(vehicle), "icône non mise en cache pour " + vehicle);
        }
    }
}
