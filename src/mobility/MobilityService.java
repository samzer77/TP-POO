
package mobility;

import java.time.LocalDateTime;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import mobility.errors.RentalRejectedException;
import mobility.errors.StationFullException;
import mobility.logging.EventLogger;
import mobility.logging.FileEventLogger;

import mobility.observer.MobilityObserver;

public class MobilityService {

    private final List<Rental> rentals = new ArrayList<>();
    private final EventLogger logger;
    private final List<MobilityObserver> observers = new ArrayList<>();

    // Constructeur par défaut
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

    // Journalisation des informations
    private void logInfo(String message) {
        try {
            logger.logInfo(message);
        } catch (IOException e) {
            // Une erreur de journalisation ne doit pas annuler l'opération.
        }
    }

    // Journalisation des erreurs techniques
    private void logError(String message) {
        try {
            logger.logError(message);
        } catch (IOException e) {
            // Ne pas masquer l'erreur initiale.
        }
    }


    public void addObserver(MobilityObserver observer) {
    if (observer == null) {
        throw new IllegalArgumentException("Observer cannot be null");
    }
    observers.add(observer);
}

public void removeObserver(MobilityObserver observer) {
    observers.remove(observer);
}

private void notifyObservers(String event, Rental rental) {
    for (MobilityObserver observer : observers) {
        try {
            observer.update(event, rental);
        } catch (RuntimeException e) {
            // L'échec d'un observateur ne doit pas affecter les autres.
        }
    }
}

    // Emprunter un vélo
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

        // 2. Vérifier si le vélo possède déjà une location active
        if (hasActiveRental(bike)) {
            logInfo("Rental refused: Bike already has an active rental - "
                    + bike.getId());

            throw new RentalRejectedException(
                    "Bike already has an active rental"
            );
        }

        // 3. Vérifier la présence du vélo dans la station
        if (!station.containsBike(bike)) {
            throw new IllegalArgumentException(
                    "Bike does not belong to this station"
            );
        }

        // 4. Vérifier la disponibilité et la batterie
        if (!bike.canBeRented()) {
            logInfo("Rental refused: Bike cannot be rented - "
                    + bike.getId());

            throw new RentalRejectedException(
                    "Bike cannot be rented"
            );
        }

        // 5. Toutes les vérifications sont passées
        // On peut maintenant effectuer l'emprunt.
        station.removeBike(bike);
        bike.setAvailable(false);

        Rental rental = new Rental(user, bike, startTime);

        rentals.add(rental);

        logInfo("Rental accepted: " + bike.getId());

        notifyObservers("RENTAL_CREATED", rental);

        return rental;
    }

    // Restituer un vélo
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
            logInfo("Return refused: Rental is not active");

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
            logInfo("Return refused: Bike already present in station");

            throw new RentalRejectedException(
                    "Bike is already present in this station"
            );
        }

        // 5. Vérifier la capacité de la station
        if (station.isFull()) {
            logInfo("Return refused: Station is full - "
                    + station.getName());

            throw new StationFullException(
                    "Station is full"
            );
        }

        // 6. Toutes les vérifications sont passées
        // On effectue la restitution.
        station.addBike(bike);
        bike.setAvailable(true);
        rental.finish(returnTime);

        logInfo("Bike returned: " + bike.getId());
        notifyObservers("BIKE_RETURNED", rental);
    }

    // Vérifier si un vélo possède déjà une location active
    private boolean hasActiveRental(Bike bike) {
        return rentals.stream()
                .anyMatch(rental ->
                        rental.getBike().equals(bike)
                                && rental.isActive()
                );
    }
}
