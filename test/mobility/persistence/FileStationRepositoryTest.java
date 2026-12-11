
package mobility.persistence;

import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileStationRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldSaveAndLoadStationsCorrectly() throws PersistenceException {

        // Arrange : création de l'état initial
        Station campus = new Station("Campus Nord", 10);
        Station bibliotheque = new Station("Bibliothèque", 5);

        Bike classicBike = new Bike("B-104");
        ElectricBike electricBike = new ElectricBike("E-204", 75);

        campus.addBike(classicBike);
        bibliotheque.addBike(electricBike);

        List<Station> originalStations = List.of(campus, bibliotheque);

        Path file = tempDir.resolve("stations.txt");
        StationRepository repository = new FileStationRepository(file);

        // Act : sauvegarde puis chargement
        repository.save(originalStations);
        List<Station> loadedStations = repository.load();

        // Assert : nombre de stations
        assertEquals(2, loadedStations.size());

        // Vérification de la première station
        Station loadedCampus = loadedStations.get(0);

        assertEquals("Campus Nord", loadedCampus.getName());
        assertEquals(10, loadedCampus.getCapacity());
        assertEquals(1, loadedCampus.getBikes().size());

        Bike loadedClassicBike = loadedCampus.getBikes().get(0);

        assertEquals("B-104", loadedClassicBike.getId());
        assertFalse(loadedClassicBike instanceof ElectricBike);

        // Vérification de la deuxième station
        Station loadedLibrary = loadedStations.get(1);

        assertEquals("Bibliothèque", loadedLibrary.getName());
        assertEquals(5, loadedLibrary.getCapacity());
        assertEquals(1, loadedLibrary.getBikes().size());

        Bike loadedElectricBike = loadedLibrary.getBikes().get(0);

        assertInstanceOf(ElectricBike.class, loadedElectricBike);

        ElectricBike electric = (ElectricBike) loadedElectricBike;

        assertEquals("E-204", electric.getId());
        assertEquals(75, electric.getBatteryLevel());
    }

    @Test
    void shouldThrowExceptionWhenFileDoesNotExist() {

        Path file = tempDir.resolve("missing.txt");
        StationRepository repository = new FileStationRepository(file);

        assertThrows(
                PersistenceException.class,
                () -> repository.load()
        );
    }

    @Test
    void shouldRejectInvalidFileWithoutReturningPartialData()
            throws IOException {

        Path file = tempDir.resolve("invalid.txt");

        String invalidContent =
                "STATION|Q2FtcHVzIE5vcmQ=|10\n"
                + "BIKE|CLASSIC\n";

        Files.writeString(file, invalidContent);

        StationRepository repository = new FileStationRepository(file);

        assertThrows(
                PersistenceException.class,
                () -> repository.load()
        );
    }

    @Test
    void shouldRejectBikeWhenStationCapacityIsExceeded()
            throws IOException {

        Path file = tempDir.resolve("full-station.txt");

        String invalidContent =
                "STATION|Q2FtcHVzIE5vcmQ=|1\n"
                + "BIKE|CLASSIC|Qi0xMDQ=\n"
                + "BIKE|CLASSIC|Qi0xMDU=\n";

        Files.writeString(file, invalidContent);

        StationRepository repository = new FileStationRepository(file);

        assertThrows(
                PersistenceException.class,
                () -> repository.load()
        );
    }

    @Test
    void shouldRejectElectricBikeWithInvalidBatteryLevel()
            throws IOException {

        Path file = tempDir.resolve("invalid-battery.txt");

        String invalidContent =
                "STATION|Q2FtcHVzIE5vcmQ=|10\n"
                + "BIKE|ELECTRIC|RS0yMDQ=|150\n";

        Files.writeString(file, invalidContent);

        StationRepository repository = new FileStationRepository(file);

        assertThrows(
                PersistenceException.class,
                () -> repository.load()
        );
    }
}
