
package mobility.persistence;

import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryStationRepositoryTest {

    @Test
    void shouldSaveAndLoadStationsInMemory()
            throws PersistenceException {

        // Arrange
        Station campus = new Station("Campus Nord", 10);
        Station library = new Station("Bibliothèque", 5);

        Bike classicBike = new Bike("B-104");
        ElectricBike electricBike = new ElectricBike("E-204", 75);

        campus.addBike(classicBike);
        library.addBike(electricBike);

        List<Station> originalStations = List.of(campus, library);

        StationRepository repository = new InMemoryStationRepository();

        // Act
        repository.save(originalStations);
        List<Station> loadedStations = repository.load();

        // Assert
        assertEquals(2, loadedStations.size());

        assertEquals("Campus Nord", loadedStations.get(0).getName());
        assertEquals(10, loadedStations.get(0).getCapacity());

        assertEquals("Bibliothèque", loadedStations.get(1).getName());
        assertEquals(5, loadedStations.get(1).getCapacity());

        assertEquals("B-104",
                loadedStations.get(0).getBikes().get(0).getId());

        Bike restoredBike = loadedStations.get(1).getBikes().get(0);

        assertInstanceOf(ElectricBike.class, restoredBike);

        ElectricBike restoredElectricBike = (ElectricBike) restoredBike;

        assertEquals("E-204", restoredElectricBike.getId());
        assertEquals(75, restoredElectricBike.getBatteryLevel());
    }

    @Test
    void shouldNotReturnOriginalObjects()
            throws PersistenceException {

        Station campus = new Station("Campus Nord", 10);
        Bike bike = new Bike("B-104");

        campus.addBike(bike);

        StationRepository repository = new InMemoryStationRepository();

        repository.save(List.of(campus));

        List<Station> loadedStations = repository.load();

        assertNotSame(campus, loadedStations.get(0));

        assertNotSame(
                bike,
                loadedStations.get(0).getBikes().get(0)
        );
    }

    @Test
    void shouldNotSaveModificationsMadeAfterSaving()
            throws PersistenceException {

        Station campus = new Station("Campus Nord", 10);

        Bike firstBike = new Bike("B-104");
        campus.addBike(firstBike);

        StationRepository repository = new InMemoryStationRepository();

        // Sauvegarde de l'état initial
        repository.save(List.of(campus));

        // Modification de l'objet d'origine après la sauvegarde
        Bike secondBike = new Bike("B-105");
        campus.addBike(secondBike);

        // Chargement de l'état sauvegardé
        List<Station> loadedStations = repository.load();

        assertEquals(1, loadedStations.get(0).getBikes().size());

        assertEquals(
                "B-104",
                loadedStations.get(0).getBikes().get(0).getId()
        );
    }

    @Test
    void shouldThrowExceptionWhenLoadingBeforeSaving() {

        StationRepository repository = new InMemoryStationRepository();

        assertThrows(
                PersistenceException.class,
                () -> repository.load()
        );
    }
}
