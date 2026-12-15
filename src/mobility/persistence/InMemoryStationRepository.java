
package mobility.persistence;

import java.util.List;

import mobility.Station;

public class InMemoryStationRepository implements StationRepository {

    private final StationSerializer serializer;
    private String savedData;

    public InMemoryStationRepository() {
        this.serializer = new StationSerializer();
        this.savedData = null;
    }

    @Override
    public void save(List<Station> stations) throws PersistenceException {

        // On transforme les objets en texte pour créer une copie indépendante.
        savedData = serializer.serialize(stations);
    }

    @Override
    public List<Station> load() throws PersistenceException {

        if (savedData == null) {
            throw new PersistenceException(
                    "No station data has been saved");
        }

        // On reconstruit de nouveaux objets à partir de la sauvegarde.
        return serializer.deserialize(savedData);
    }
}
