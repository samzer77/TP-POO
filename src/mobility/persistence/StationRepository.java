
package mobility.persistence;

import java.util.List;
import mobility.Station;

public interface StationRepository {

    void save(List<Station> stations) throws PersistenceException;

    List<Station> load() throws PersistenceException;
}
