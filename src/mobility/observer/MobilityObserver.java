
package mobility.observer;

import mobility.Rental;

public interface MobilityObserver {

    void update(String event, Rental rental);
}
