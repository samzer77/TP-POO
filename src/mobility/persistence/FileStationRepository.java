
package mobility.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import mobility.Station;

public class FileStationRepository implements StationRepository {

    private final Path filePath;
    private final StationSerializer serializer;

    public FileStationRepository(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null");
        }

        this.filePath = filePath;
        this.serializer = new StationSerializer();
    }

    @Override
    public void save(List<Station> stations) throws PersistenceException {

        try {
            String content = serializer.serialize(stations);

            Path parent = filePath.getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(
                    filePath,
                    content,
                    StandardCharsets.UTF_8
            );

        } catch (IOException e) {
            throw new PersistenceException(
                    "Unable to write station data to file", e);
        }
    }

    @Override
    public List<Station> load() throws PersistenceException {

        if (!Files.exists(filePath)) {
            throw new PersistenceException(
                    "Persistence file does not exist: " + filePath);
        }

        try {
            String content = Files.readString(
                    filePath,
                    StandardCharsets.UTF_8
            );

            return serializer.deserialize(content);

        } catch (IOException e) {
            throw new PersistenceException(
                    "Unable to read station data from file", e);
        }
    }
}
