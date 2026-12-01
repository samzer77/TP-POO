
package mobility;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ElectricBikeTest {

    // Batterie à 5 % : emprunt refusé
    @Test
    void batteryAt5PercentDoesNotAllowRental() {
        Bike bike = new ElectricBike("EB-101", 5);

        assertFalse(bike.canBeRented());
    }

    // Batterie à 10 % : emprunt autorisé
    @Test
    void batteryAtThresholdAllowsRental() {
        Bike bike = new ElectricBike("EB-201", 10);

        assertTrue(bike.canBeRented());
    }

    // Batterie à 50 % : emprunt autorisé
    @Test
    void batteryAt50PercentAllowsRental() {
        Bike bike = new ElectricBike("EB-301", 50);

        assertTrue(bike.canBeRented());
    }

    // Batterie négative : exception
    @Test
    void negativeBatteryIsRejected() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ElectricBike("EB-NEG", -1)
        );
    }

    // Batterie supérieure à 100 % : exception
    @Test
    void batteryAbove100IsRejected() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ElectricBike("EB-OVER", 101)
        );
    }
}
