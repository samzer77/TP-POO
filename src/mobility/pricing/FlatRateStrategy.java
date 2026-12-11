package mobility.pricing;

import mobility.Rental;

public class FlatRateStrategy implements TariffStrategy {

    private static final double PRICE = 2.0;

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

        return PRICE;
    }
}