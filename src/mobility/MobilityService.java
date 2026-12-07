package mobility;

import java.time.LocalDateTime;
import mobility.errors.RentalRejectedException;
import mobility.errors.StationFullException;
import mobility.logging.EventLogger;
import mobility.logging.FileEventLogger;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


public class MobilityService {
    private List<Rental> rentals = new ArrayList<>();
    private final EventLogger logger;
// Constructeur compatible avec l'ancien code
public MobilityService() {
    this(new FileEventLogger(Path.of("mobility.log")));
}

// Constructeur avec injection du logger
public MobilityService(EventLogger logger) {
    if (logger == null) {
        throw new IllegalArgumentException("Logger cannot be null");
    }

    this.logger = logger;
}

private void logInfo(String message) {
    try {
        logger.logInfo(message);
    } catch (IOException e) {
        // Une erreur de journalisation ne doit pas annuler l'opération.
    }
}

private void logError(String message) {
    try {
        logger.logError(message);
    } catch (IOException e) {
        // Une erreur de journalisation ne doit pas masquer
        // l'exception métier ou technique initiale.
    }}
   public Rental rentBike(
        User user,
        Bike bike,
        Station station,
        LocalDateTime startTime) {

    // 1. Vérification des paramètres
    if (user == null || bike == null
            || station == null || startTime == null) {
            
        throw new IllegalArgumentException(
                "Invalid rental parameters"
        );
    }

    // 2. Vérifier la présence du vélo
    if (!station.containsBike(bike)) {
        throw new IllegalArgumentException(
                "Bike does not belong to this station"
        );
    }

    // 3. Vérifier la disponibilité et la batterie
   if (!bike.canBeRented()) {
    logError("Rental refused: Bike cannot be rented - " + bike.getId());

    throw new RentalRejectedException(
            "Bike cannot be rented"
    );
}
    // 4. Vérifier l'absence d'une location active
   if (hasActiveRental(bike)) {
    logError("Rental refused: Bike already has an active rental - " + bike.getId());

    throw new RentalRejectedException(
            "Bike already has an active rental"
    );
}

    // 5. Toutes les vérifications sont passées :
    // on peut maintenant modifier les objets.

    station.removeBike(bike);
    bike.setAvailable(false);

    Rental rental = new Rental(user, bike, startTime);

    rentals.add(rental);
    logInfo("Rental accepted: " + bike.getId());

    return rental;
}
public void returnBike(
        Rental rental,
        Station station,
        LocalDateTime returnTime) {

    // 1. Vérifier les paramètres
    if (rental == null || station == null || returnTime == null) {
        throw new IllegalArgumentException(
                "Invalid return parameters"
        );
    }

    // 2. Vérifier que la location est active
    if (!rental.isActive()) {
        throw new RentalRejectedException(
                "Rental is not active"
        );
    }

    // 3. Vérifier la date de restitution
    if (returnTime.isBefore(rental.getStartTime())) {
        throw new IllegalArgumentException(
                "Invalid return time"
        );
    }

    Bike bike = rental.getBike();

    // 4. Vérifier que le vélo n'est pas déjà dans la station
    if (station.containsBike(bike)) {
        throw new RentalRejectedException(
                "Bike is already present in this station"
        );
    }

    // 5. Vérifier la capacité de la station
    if (station.isFull()) {
    logError("Return refused: Station is full - " + station.getName());

    throw new StationFullException(
            "Station is full"
    );
}

    // 6. Toutes les vérifications sont passées :
    // on effectue la restitution.

    station.addBike(bike);
    bike.setAvailable(true);
    rental.finish(returnTime);
    logInfo("Bike returned: " + bike.getId());
}
private boolean hasActiveRental(Bike bike) {
    return rentals.stream()
            .anyMatch(rental ->
                rental.getBike().equals(bike)
                && rental.isActive()
            );
}

}
