
package mobility;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

class MobilityServiceTest {

    // 3.1 Emprunter un vélo classique
    @Test
    void rentClassicBike() {

        User alice = new User("U01", "Alice");

        Bike bike = new Bike("B-104");
        Bike otherBike = new Bike("B-105");

        Station campus = new Station("Campus Nord", 10);

        campus.addBike(bike);
        campus.addBike(otherBike);

        MobilityService service = new MobilityService();

        LocalDateTime start = LocalDateTime.now();

        Rental rental = service.rentBike(
            alice, bike, campus, start
        );

        assertNotNull(rental);
        assertTrue(rental.isActive());

        assertEquals(alice, rental.getUser());
        assertEquals(bike, rental.getBike());

        assertFalse(campus.containsBike(bike));
        assertFalse(bike.isAvailable());

        // L'autre vélo ne doit pas être modifié
        assertTrue(campus.containsBike(otherBike));
        assertTrue(otherBike.isAvailable());
    }


    // 3.2 Emprunter un vélo électrique
    @Test
    void rentElectricBike() {

        User alice = new User("U01", "Alice");

        // Référence de type Bike, objet ElectricBike
        Bike bike = new ElectricBike("EB-201", 50);

        Station campus = new Station("Campus Nord", 10);
        campus.addBike(bike);

        MobilityService service = new MobilityService();

        LocalDateTime start = LocalDateTime.now();

        Rental rental = service.rentBike(
            alice, bike, campus, start
        );

        assertNotNull(rental);
        assertTrue(rental.isActive());

        assertEquals(bike, rental.getBike());
        assertFalse(bike.isAvailable());
        assertFalse(campus.containsBike(bike));
    }


    // 3.3 Restituer un vélo
    @Test
    void returnBike() {

        User alice = new User("U01", "Alice");

        Bike bike = new Bike("B-104");

        Station campus = new Station("Campus Nord", 10);
        Station library = new Station("Bibliothèque", 10);

        campus.addBike(bike);

        MobilityService service = new MobilityService();

        LocalDateTime start = LocalDateTime.now();
        Rental rental = service.rentBike(
            alice, bike, campus, start
        );

        LocalDateTime returnTime = start.plusHours(1);

        service.returnBike(rental, library, returnTime);

        assertFalse(rental.isActive());

        assertEquals(returnTime, rental.getReturnTime());

        assertTrue(library.containsBike(bike));
        assertTrue(bike.isAvailable());
    }


    // 4.1 Batterie insuffisante
    @Test
    void insufficientBatteryRefusesRental() {

        User alice = new User("U01", "Alice");

        Bike bike = new ElectricBike("EB-101", 5);

        Station campus = new Station("Campus Nord", 10);
        campus.addBike(bike);

        MobilityService service = new MobilityService();

        LocalDateTime start = LocalDateTime.now();

        // État avant l'emprunt
        assertTrue(campus.containsBike(bike));
        assertTrue(bike.isAvailable());

        assertThrows(
            IllegalStateException.class,
            () -> service.rentBike(alice, bike, campus, start)
        );

        // État après le refus
        assertTrue(campus.containsBike(bike));
        assertTrue(bike.isAvailable());
    }


    // 4.2 Deuxième emprunt du même vélo
    @Test
    void secondRentalIsRejected() {

        User alice = new User("U01", "Alice");
        User bob = new User("U02", "Bob");

        Bike bike = new ElectricBike("EB-201", 50);

        Station campus = new Station("Campus Nord", 10);
        campus.addBike(bike);

        MobilityService service = new MobilityService();

        LocalDateTime start = LocalDateTime.now();

        // Premier emprunt
        Rental firstRental = service.rentBike(
            alice, bike, campus, start
        );

        // Vérification de l'état avant le deuxième emprunt
        assertTrue(firstRental.isActive());
        assertFalse(bike.isAvailable());

        // Deuxième emprunt : refus attendu
        assertThrows(
            IllegalStateException.class,
            () -> service.rentBike(
                bob, bike, campus, start.plusMinutes(5)
            )
        );

        // La première location doit rester active
        assertTrue(firstRental.isActive());

        // Le vélo doit rester indisponible
        assertFalse(bike.isAvailable());

        // Le vélo ne doit pas être revenu dans la station
        assertFalse(campus.containsBike(bike));
    }


    // 4.3 Restitution dans une station pleine
    @Test
    void returnBikeToFullStationIsRejected() {

        User alice = new User("U01", "Alice");

        Bike bike = new Bike("B-104");
        Bike otherBike = new Bike("B-105");

        Station campus = new Station("Campus Nord", 10);
        Station library = new Station("Bibliothèque", 1);

        campus.addBike(bike);

        // Emprunt du vélo
        MobilityService service = new MobilityService();

        LocalDateTime start = LocalDateTime.now();

        Rental rental = service.rentBike(
            alice, bike, campus, start
        );

        // La station d'arrivée est pleine
        library.addBike(otherBike);

        assertTrue(rental.isActive());
        assertFalse(bike.isAvailable());
        assertTrue(library.containsBike(otherBike));

        // Tentative de restitution
        assertThrows(
            IllegalStateException.class,
            () -> service.returnBike(
                rental, library, start.plusHours(1)
            )
        );

        // Vérification après le refus
        assertTrue(rental.isActive());
        assertFalse(bike.isAvailable());

        assertTrue(library.containsBike(otherBike));
        assertFalse(library.containsBike(bike));
    }
}
