
import mobility.*;
import mobility.logging.FileEventLogger;
import mobility.observer.ConsoleMobilityObserver;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import mobility.persistence.FileStationRepository;
import mobility.persistence.StationRepository;
import mobility.persistence.PersistenceException;
import mobility.pricing.DurationBasedStrategy;
import mobility.pricing.TariffStrategy;
public class Main {

    static DateTimeFormatter format =
            DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {

        // SCENARIO PRINCIPAL
        System.out.println("===== SCENARIO PRINCIPAL =====");
        scenarioPrincipal();

        // TEST 7.1
        System.out.println("\n===== TEST 7.1 : STATION PLEINE =====");
        testStationPleine();

        // TEST 7.2
        System.out.println("\n===== TEST 7.2 : VELO DEJA LOUE =====");
        testVeloDejaLoue();

        // TEST 7.3
        System.out.println("\n===== TEST 7.3 : DATE DE RETOUR INVALIDE =====");
        testDateRetourInvalide();

        // TEST 7.4
        System.out.println("\n===== TEST 7.4 : RETOUR DANS UNE STATION PLEINE =====");
        testRetourStationPleine();

         System.out.println("\n===== TEST avant de commencer TP2 ");
        testFinalTP_1();

        System.out.println("\n===== TEST TP2 : POLYMORPHISME =====");
        testPolymorphisme();

        System.out.println("\n===== TEST TP2 : VELOELECT =====");
        testVeloElectrique50();

        System.out.println("\n===== TEST TP2 : BATTERIEINS =====");
        testBatterieInsuffisante();
        

        System.out.println("\n===== TEST TP2 :  =====");
        testVeloElectriqueDejaLoue();

        System.out.println("\n===== TEST TP5 : OBSERVER =====");
        testObserver();

        System.out.println("\n===== TEST TP6 : SER ET DESER =====");
        testPersistence();

        System.out.println("\n===== DEMONSTRATION FINALE TP7 =====");
scenarioFinalTP7();
    }


    // SCENARIO PRINCIPAL
    public static void scenarioPrincipal() {

        Station campus = new Station("Campus Nord", 10);
        Station bibliotheque = new Station("Bibliothèque", 10);

        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");

        campus.addBike(bike);

        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        LocalDateTime start = LocalDateTime.now();

        System.out.println("B-104 initially at Campus Nord");

        Rental rental = service.rentBike(
                alice, bike, campus, start
        );

        System.out.println("Alice rents B-104 at " + start.format(format));
        System.out.println("B-104 available: " + bike.isAvailable());

        LocalDateTime end = LocalDateTime.now();

        service.returnBike(rental, bibliotheque, end);

        System.out.println(
                "Alice returns B-104 at Bibliothèque at " + end.format(format)
        );

        System.out.println("Rental active: " + rental.isActive());

        System.out.println(
                "B-104 now at Bibliothèque: "
                + bibliotheque.containsBike(bike)
        );
    }


    // TEST 7.1 : Ajouter un vélo dans une station pleine
    public static void testStationPleine() {

        Station station = new Station("Test", 1);

        Bike b1 = new Bike("B-001");
        Bike b2 = new Bike("B-002");

        station.addBike(b1);

        try {
            station.addBike(b2);

        } catch (IllegalStateException e) {
            System.out.println("Ajout refusé : " + e.getMessage());
        }

        System.out.println("Station pleine : " + station.isFull());
        System.out.println("B-002 présent : " + station.containsBike(b2));
    }


    // TEST 7.2 : Essayer d'emprunter un vélo déjà loué
    public static void testVeloDejaLoue() {

        Station campus = new Station("Campus Nord", 10);

        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");

        campus.addBike(bike);

        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        LocalDateTime start = LocalDateTime.now();

        // Premier emprunt
        Rental rental = service.rentBike(
                alice, bike, campus, start
        );

        // Deuxième tentative avec le même vélo
        try {
            service.rentBike(
                    alice, bike, campus, LocalDateTime.now()
            );

        } catch (IllegalStateException e) {
            System.out.println("Deuxième emprunt refusé : " + e.getMessage());
        }

        System.out.println("Location toujours active : " + rental.isActive());
        System.out.println("Vélo disponible : " + bike.isAvailable());
    }


    // TEST 7.3 : Essayer de retourner le vélo avant l'heure de départ
    public static void testDateRetourInvalide() {

        User alice = new User("U01", "Alice");
        Bike bike = new Bike("B-104");

        LocalDateTime start = LocalDateTime.now();

        Rental rental = new Rental(alice, bike, start);

        // Heure de retour antérieure au départ
        LocalDateTime invalidReturn = start.minusHours(1);

        try {
            rental.finish(invalidReturn);

        } catch (IllegalArgumentException e) {
            System.out.println("Retour refusé : " + e.getMessage());
        }

        System.out.println("Location toujours active : " + rental.isActive());
    }


    // TEST 7.4 : Retourner un vélo dans une station pleine
    public static void testRetourStationPleine() {

        Station depart = new Station("Départ", 5);
        Station arrivee = new Station("Arrivée", 1);

        User alice = new User("U01", "Alice");

        Bike bike1 = new Bike("B-104");
        Bike bike2 = new Bike("B-205");

        depart.addBike(bike1);

        // On remplit la station d'arrivée
        arrivee.addBike(bike2);

        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        LocalDateTime start = LocalDateTime.now();

        // Alice emprunte B-104
        Rental rental = service.rentBike(
                alice, bike1, depart, start
        );

        // Tentative de retour dans la station pleine
        try {
            service.returnBike(
                    rental, arrivee, start.plusHours(2)
            );

        } catch (IllegalStateException e) {
            System.out.println("Retour refusé : " + e.getMessage());
        }

        // Vérification de l'état après l'échec
        System.out.println("Location toujours active : " + rental.isActive());
        System.out.println("Vélo disponible : " + bike1.isAvailable());
        System.out.println("B-104 présent à Arrivée : " + arrivee.containsBike(bike1));
        System.out.println("Station Arrivée pleine : " + arrivee.isFull());
    }

     public static void testFinalTP_1() {
        // 1. Création des stations
        Station campus = new Station("Campus Nord", 10);
        Station bibliotheque = new Station("Bibliothèque", 10);

        // 2. Création de l'utilisateur
        User alice = new User("U01", "Alice");

        // 3. Création du vélo classique
        Bike bike = new Bike("B-104");

        // 4. Ajouter le vélo à Campus Nord
        campus.addBike(bike);

        MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

        DateTimeFormatter format =
                DateTimeFormatter.ofPattern("HH:mm");

        LocalDateTime start = LocalDateTime.now();
        LocalDateTime end = start.plusHours(2);

        System.out.println("===== AVANT EMPRUNT =====");
        System.out.println("Vélo disponible : " + bike.isAvailable());
        System.out.println("Vélo à Campus Nord : " + campus.containsBike(bike));

        // 5. Alice emprunte le vélo
        Rental rental = service.rentBike(
                alice, bike, campus, start
        );

        System.out.println("\n===== APRES EMPRUNT =====");
        System.out.println("Alice emprunte B-104 à " + start.format(format));
        System.out.println("Vélo disponible : " + bike.isAvailable());
        System.out.println("Vélo à Campus Nord : " + campus.containsBike(bike));
        System.out.println("Location active : " + rental.isActive());

        // 6. Alice restitue le vélo à Bibliothèque
        service.returnBike(rental, bibliotheque, end);

        System.out.println("\n===== APRES RESTITUTION =====");
        System.out.println("Alice restitue B-104 à " + end.format(format));
        System.out.println("Location active : " + rental.isActive());
        System.out.println("Vélo disponible : " + bike.isAvailable());
        System.out.println("Vélo à Bibliothèque : " + bibliotheque.containsBike(bike));
        System.out.println("Vélo à Campus Nord : " + campus.containsBike(bike));
    }
    // TEST TP2 : Héritage et polymorphisme
// TEST TP2 : Héritage et polymorphisme
public static void testPolymorphisme() {

    Bike b1 = new Bike("B-104");
    Bike b2 = new ElectricBike("EB-201", 50);
    Bike b3 = new ElectricBike("EB-202", 5);

    // Création d'une collection commune
    List<Bike> bikes = new ArrayList<>();

    bikes.add(b1);
    bikes.add(b2);
    bikes.add(b3);

    // Parcours de la collection
    for (Bike bike : bikes) {

        System.out.println(
            bike.getId() + " : " + bike.canBeRented()
        );
    }
}

public static void testVeloElectrique50() {

    Station campus = new Station("Campus Nord", 10);
    User alice = new User("U01", "Alice");

    ElectricBike bike = new ElectricBike("EB-201", 50);

    campus.addBike(bike);

    MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

    try {
        Rental rental = service.rentBike(
            alice, bike, campus, LocalDateTime.now()
        );

        System.out.println("Emprunt autorisé !");
        System.out.println("Location active : " + rental.isActive());
        System.out.println("Vélo disponible : " + bike.isAvailable());

    } catch (IllegalStateException e) {
        System.out.println("Emprunt refusé : " + e.getMessage());
    }
}

public static void testBatterieInsuffisante() {

    Station campus = new Station("Campus Nord", 10);
    User alice = new User("U01", "Alice");

    ElectricBike bike = new ElectricBike("EB-202", 5);

    campus.addBike(bike);
MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

    try {
        service.rentBike(
            alice, bike, campus, LocalDateTime.now()
        );

    } catch (IllegalStateException e) {
        System.out.println("Emprunt refusé : " + e.getMessage());
    }

    System.out.println("Vélo disponible : " + bike.isAvailable());
    System.out.println("Vélo toujours dans la station : "
            + campus.containsBike(bike));
}

public static void testVeloElectriqueDejaLoue() {

    Station campus = new Station("Campus Nord", 10);
    User alice = new User("U01", "Alice");

    ElectricBike bike = new ElectricBike("EB-203", 50);

    campus.addBike(bike);

    MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

    // Premier emprunt
    Rental rental = service.rentBike(
        alice, bike, campus, LocalDateTime.now()
    );

    System.out.println("Premier emprunt autorisé.");

    // Deuxième emprunt
    try {
        service.rentBike(
            alice, bike, campus, LocalDateTime.now()
        );

    } catch (IllegalArgumentException | IllegalStateException e) {
        System.out.println("Deuxième emprunt refusé : " + e.getMessage());
    }

    System.out.println("Location toujours active : " + rental.isActive());
    System.out.println("Vélo disponible : " + bike.isAvailable());
}
 
public static void testObserver() {

    System.out.println("===== TEST TP5 : OBSERVER =====");

    // 1. Création des objets
    Station campus = new Station("Campus Nord", 10);
    Station bibliotheque = new Station("Bibliothèque", 10);

    User alice = new User("U01", "Alice");
    Bike bike = new Bike("B-104");

    campus.addBike(bike);

    // 2. Création du service
    MobilityService service = new MobilityService(
        new FileEventLogger(Path.of("mobility.log"))
);

    // 3. Enregistrement de deux observateurs
    service.addObserver(new ConsoleMobilityObserver());
    service.addObserver(new ConsoleMobilityObserver());

    // 4. Emprunt du vélo
    LocalDateTime start = LocalDateTime.now();

    Rental rental = service.rentBike(
        alice, bike, campus, start
    );

    System.out.println("Location active : " + rental.isActive());

    // 5. Retour du vélo
    LocalDateTime end = start.plusMinutes(30);

    service.returnBike(
        rental, bibliotheque, end
    );

    System.out.println("Location active : " + rental.isActive());
}


public static void testPersistence() {

    System.out.println("===== TEST TP6 : PERSISTENCE =====");

    try {
        Station campus = new Station("Campus Nord", 10);
        Station bibliotheque = new Station("Bibliothèque", 5);

        Bike classicBike = new Bike("B-104");
        ElectricBike electricBike = new ElectricBike("E-204", 75);

        campus.addBike(classicBike);
        bibliotheque.addBike(electricBike);

        List<Station> stations = List.of(campus, bibliotheque);

        // Sauvegarde dans le dossier du projet
        StationRepository repository =
                new FileStationRepository(Path.of("stations.txt"));

        repository.save(stations);

        System.out.println("Sauvegarde réussie !");

        // Chargement
        List<Station> loadedStations = repository.load();

        // Vérification de la restauration
Station loadedCampus = loadedStations.get(0);
Station loadedLibrary = loadedStations.get(1);

System.out.println("\n===== VERIFICATION =====");

System.out.println("Campus Nord restauré : "
        + loadedCampus.getName().equals(campus.getName()));

System.out.println("Capacité conservée : "
        + (loadedCampus.getCapacity() == campus.getCapacity()));

System.out.println("Vélo classique restauré : "
        + loadedCampus.getBikes().get(0).getId());

System.out.println("Bibliothèque restaurée : "
        + loadedLibrary.getName());

Bike restoredBike = loadedLibrary.getBikes().get(0);

System.out.println("Vélo électrique restauré : "
        + (restoredBike instanceof ElectricBike));

if (restoredBike instanceof ElectricBike electric) {
    System.out.println("Batterie conservée : "
            + (electric.getBatteryLevel() == 75));
}

// Les objets restaurés sont de nouvelles instances
System.out.println("Nouvelle instance de station : "
        + (loadedCampus != campus));

System.out.println("Nouvelle instance de vélo : "
        + (loadedCampus.getBikes().get(0) != classicBike));

        System.out.println("Nombre de stations : " + loadedStations.size());

        for (Station station : loadedStations) {
            System.out.println("Station : " + station.getName());
            System.out.println("Capacité : " + station.getCapacity());

            for (Bike bike : station.getBikes()) {
                System.out.println("Vélo : " + bike.getId());

                if (bike instanceof ElectricBike electric) {
                    System.out.println(
                            "Batterie : " + electric.getBatteryLevel() + "%");
                }
            }
        }

    } catch (PersistenceException e) {
        System.out.println("Erreur de persistance : " + e.getMessage());
    }
}



public static void scenarioFinalTP7() {

    System.out.println("\n===== SCENARIO FINAL TP7 =====");

    try {
        // 1. Création des stations
        Station campus = new Station("Campus Nord", 10);
        Station bibliotheque = new Station("Bibliothèque", 5);

        // 2. Création des vélos
        Bike classicBike = new Bike("B-104");
        ElectricBike electricBike = new ElectricBike("E-204", 75);

        campus.addBike(classicBike);
        campus.addBike(electricBike);

        // 3. Création de l'utilisateur et du service
        User alice = new User("U01", "Alice");

        MobilityService service = new MobilityService(
            new FileEventLogger(Path.of("mobility.log"))
        );

        service.addObserver(new ConsoleMobilityObserver());

        // 4. Alice emprunte le vélo électrique
        LocalDateTime start = LocalDateTime.now();

        Rental rental = service.rentBike(
            alice, electricBike, campus, start
        );

        System.out.println("Emprunt effectué par Alice.");
        System.out.println("Location active : " + rental.isActive());

        // 5. Restitution après 45 minutes
        LocalDateTime end = start.plusMinutes(45);

        service.returnBike(rental, bibliotheque, end);

        System.out.println("Vélo restitué à la Bibliothèque.");
        System.out.println("Location active : " + rental.isActive());

        // 6. Calcul du tarif
        TariffStrategy tariff = new DurationBasedStrategy();

        double cost = rental.calculateCost(tariff);

        System.out.printf("Durée : 45 minutes%n");
        System.out.printf("Coût de la location : %.2f €%n", cost);

        // 7. Sauvegarde des stations
        List<Station> stations = List.of(campus, bibliotheque);

        StationRepository repository =
            new FileStationRepository(Path.of("stations-tp7.txt"));

        repository.save(stations);

        System.out.println("\nSauvegarde des stations réussie.");

        // 8. Rechargement des stations
        List<Station> restoredStations = repository.load();

        System.out.println("Rechargement réussi.");
        System.out.println("Nombre de stations restaurées : "
            + restoredStations.size());

        // 9. Vérification des données restaurées
        for (Station station : restoredStations) {

            System.out.println("\nStation : " + station.getName());
            System.out.println("Capacité : " + station.getCapacity());

            for (Bike bike : station.getBikes()) {

                System.out.println("Vélo : " + bike.getId());

                if (bike instanceof ElectricBike electric) {
                    System.out.println("Batterie : "
                        + electric.getBatteryLevel() + "%");
                }
            }
        }

    } catch (PersistenceException e) {
        System.out.println("Erreur de persistance : " + e.getMessage());
    }
}

}
