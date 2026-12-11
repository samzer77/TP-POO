
package mobility;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BikeTest {

    @Test
    void classicBikeInitiallyAvailable() {
        Bike bike = new Bike("B-104");

        assertTrue(bike.canBeRented());
    }

    @Test
    void classicBikeCannotBeRentedWhenUnavailable() {
        Bike bike = new Bike("B-104");
        bike.setAvailable(false);

        assertFalse(bike.canBeRented());
    }

    @Test
    void classicBikeCanBeRentedWhenAvailableAgain() {
        Bike bike = new Bike("B-104");

        bike.setAvailable(false);
        bike.setAvailable(true);

        assertTrue(bike.canBeRented());
    }
}
