package mobility.pricing;

import java.time.Duration;

import mobility.Rental;

public class DurationBasedStrategy implements TariffStrategy {

    private static final double PRICE_PER_MINUTE = 0.05;

    @Override
    public double calculateCost(Rental rental) {

        if (rental == null) {
            throw new IllegalArgumentException("Rental cannot be null");
        }

        if (rental.isActive()) {
            throw new IllegalStateException(
                "Cannot calculate cost for an active rental"
            );
        }

        long minutes = Duration.between(
            rental.getStartTime(),
            rental.getReturnTime()
        ).toMinutes();

        return minutes * PRICE_PER_MINUTE;
    }
}