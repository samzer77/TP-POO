package mobility.pricing;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import mobility.Bike;
import mobility.Rental;
import mobility.User;

class TariffStrategyTest {

    @Test
    void flatRateAlwaysCostsTwoEuros() {

        Rental rental = new Rental(
            new User("U01", "Alice"),
            new Bike("B-101"),
            LocalDateTime.of(2026, 12, 11, 10, 0)
        );

        rental.finish(
            LocalDateTime.of(2026, 12, 11, 10, 10)
        );

        TariffStrategy strategy = new FlatRateStrategy();

        assertEquals(2.0, rental.calculateCost(strategy), 0.001);
    }

    @Test
    void durationBasedCostsFiftyCentsForTenMinutes() {

        Rental rental = new Rental(
            new User("U01", "Alice"),
            new Bike("B-101"),
            LocalDateTime.of(2026, 12, 11, 10, 0)
        );

        rental.finish(
            LocalDateTime.of(2026, 12, 11, 10, 10)
        );

        TariffStrategy strategy = new DurationBasedStrategy();

        assertEquals(0.50, rental.calculateCost(strategy), 0.001);
    }

    @Test
    void durationBasedIgnoresIncompleteMinutes() {

        Rental rental = new Rental(
            new User("U01", "Alice"),
            new Bike("B-101"),
            LocalDateTime.of(2026, 12, 11, 10, 0)
        );

        rental.finish(
            LocalDateTime.of(2026, 12, 11, 10, 0, 59)
        );

        TariffStrategy strategy = new DurationBasedStrategy();

        assertEquals(0.0, rental.calculateCost(strategy), 0.001);
    }

    @Test
    void cannotCalculateCostForActiveRental() {

        Rental rental = new Rental(
            new User("U01", "Alice"),
            new Bike("B-101"),
            LocalDateTime.now()
        );

        TariffStrategy strategy = new FlatRateStrategy();

        assertThrows(
            IllegalStateException.class,
            () -> rental.calculateCost(strategy)
        );
    }

    @Test
    void sameRentalCanUseDifferentStrategies() {

        LocalDateTime start = LocalDateTime.of(2026, 12, 11, 10, 0);

        Rental rental = new Rental(
            new User("U01", "Alice"),
            new Bike("B-101"),
            start
        );

        rental.finish(start.plusMinutes(10));

        double flatCost = rental.calculateCost(new FlatRateStrategy());
        double durationCost = rental.calculateCost(new DurationBasedStrategy());

        assertEquals(2.0, flatCost, 0.001);
        assertEquals(0.50, durationCost, 0.001);

        // Le calcul ne doit pas modifier la location
        assertFalse(rental.isActive());
        assertEquals(start.plusMinutes(10), rental.getReturnTime());
    }
}