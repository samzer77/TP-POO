
package mobility.observer;

import mobility.Rental;

public class ConsoleMobilityObserver implements MobilityObserver {

    @Override
    public void update(String event, Rental rental) {
        System.out.println(
            "[MOBILITY EVENT] " + event
            + " - Bike: " + rental.getBike().getId()
            + " - User: " + rental.getUser().getName()
        );
    }
}
