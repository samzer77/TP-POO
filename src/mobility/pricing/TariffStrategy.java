package mobility.pricing;

import mobility.Rental;

public interface TariffStrategy {

    double calculateCost(Rental rental);
}