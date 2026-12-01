
package mobility;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BikeTest {

    @Test
    void classicBikeInitiallyAvailable() {
        Bike bike = new Bike("B-104");

        assertTrue(bike.canBeRented());
    }
}
