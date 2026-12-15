
package mobility.observer;

import mobility.*;
import mobility.errors.RentalRejectedException;
import mobility.errors.StationFullException;
import mobility.logging.FileEventLogger;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class MobilityObserverTest {

    @Test
    void observersAreNotifiedAfterSuccessfulRental() {
        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        Station station = new Station("Campus Nord", 5);
        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");

        station.addBike(bike);

        AtomicInteger notifications = new AtomicInteger();

        service.addObserver((event, rental) -> {
            assertEquals("RENTAL_CREATED", event);
            assertNotNull(rental);
            notifications.incrementAndGet();
        });

        Rental rental = service.rentBike(
                alice, bike, station,
                LocalDateTime.of(2026, 12, 11, 10, 0)
        );

        assertNotNull(rental);
        assertEquals(1, notifications.get());
        assertTrue(rental.isActive());
    }

    @Test
    void observersAreNotifiedAfterSuccessfulReturn() {
        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        Station departure = new Station("Campus Nord", 5);
        Station arrival = new Station("Bibliothèque", 5);

        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");

        departure.addBike(bike);

        LocalDateTime start =
                LocalDateTime.of(2026, 12, 11, 10, 0);

        Rental rental = service.rentBike(
                alice, bike, departure, start
        );

        AtomicInteger notifications = new AtomicInteger();

        service.addObserver((event, returnedRental) -> {
            assertEquals("BIKE_RETURNED", event);
            assertEquals(rental, returnedRental);
            notifications.incrementAndGet();
        });

        service.returnBike(
                rental, arrival, start.plusMinutes(30)
        );

        assertEquals(1, notifications.get());
        assertFalse(rental.isActive());
        assertTrue(arrival.containsBike(bike));
    }

    @Test
    void observersAreNotNotifiedAfterRefusedRental() {
       MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        Station station = new Station("Campus Nord", 5);
        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");

        station.addBike(bike);

        AtomicInteger notifications = new AtomicInteger();

        service.addObserver((event, rental) ->
                notifications.incrementAndGet()
        );

        // Premier emprunt réussi
        service.rentBike(
                alice, bike, station, LocalDateTime.now()
        );

        // Deuxième emprunt refusé
        assertThrows(RentalRejectedException.class, () ->
                service.rentBike(
                        alice, bike, station, LocalDateTime.now()
                )
        );

        // Seul le premier emprunt a généré une notification
        assertEquals(1, notifications.get());
    }

    @Test
    void observersAreNotNotifiedAfterRefusedReturn() {
        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        Station departure = new Station("Départ", 5);
        Station arrival = new Station("Arrivée", 1);

        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");
        Bike otherBike = new Bike("B-205");

        departure.addBike(bike);
        arrival.addBike(otherBike);

        LocalDateTime start = LocalDateTime.now();

        Rental rental = service.rentBike(
                alice, bike, departure, start
        );

        AtomicInteger notifications = new AtomicInteger();

        service.addObserver((event, returnedRental) ->
                notifications.incrementAndGet()
        );

        // Retour refusé car la station est pleine
        assertThrows(StationFullException.class, () ->
                service.returnBike(
                        rental, arrival, start.plusMinutes(30)
                )
        );

        // Aucun événement de retour ne doit être envoyé
        assertEquals(0, notifications.get());
        assertTrue(rental.isActive());
        assertFalse(bike.isAvailable());
    }

    @Test
    void observerFailureDoesNotPreventOtherObserversFromBeingNotified() {
        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        Station station = new Station("Campus Nord", 5);
        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");

        station.addBike(bike);

        AtomicInteger notifications = new AtomicInteger();

        // Premier observateur : provoque volontairement une erreur
        service.addObserver((event, rental) -> {
            throw new RuntimeException("Observer failure");
        });

        // Deuxième observateur : doit quand même être notifié
        service.addObserver((event, rental) ->
                notifications.incrementAndGet()
        );

        Rental rental = service.rentBike(
                alice, bike, station, LocalDateTime.now()
        );

        assertNotNull(rental);
        assertEquals(1, notifications.get());

        // L'erreur de l'observateur n'a pas annulé la location
        assertTrue(rental.isActive());
        assertFalse(bike.isAvailable());
    }

    @Test
    void removedObserverIsNoLongerNotified() {
        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        Station station = new Station("Campus Nord", 5);
        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");

        station.addBike(bike);

        AtomicInteger notifications = new AtomicInteger();

        mobility.observer.MobilityObserver observer =
                (event, rental) -> notifications.incrementAndGet();

        service.addObserver(observer);
        service.removeObserver(observer);

        service.rentBike(
                alice, bike, station, LocalDateTime.now()
        );

        assertEquals(0, notifications.get());
    }
}
