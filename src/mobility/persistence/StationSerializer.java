
package mobility.persistence;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import mobility.Bike;
import mobility.ElectricBike;
import mobility.Station;

public class StationSerializer {

    public String serialize(List<Station> stations)
            throws PersistenceException {

        if (stations == null) {
            throw new PersistenceException("Station list cannot be null");
        }

        StringBuilder content = new StringBuilder();

        for (Station station : stations) {

            if (station == null) {
                throw new PersistenceException("Station cannot be null");
            }

            String encodedName = encode(station.getName());

            content.append("STATION|")
                   .append(encodedName)
                   .append("|")
                   .append(station.getCapacity())
                   .append("\n");

            for (Bike bike : station.getBikes()) {

                if (bike instanceof ElectricBike electricBike) {

                    content.append("BIKE|ELECTRIC|")
                           .append(encode(bike.getId()))
                           .append("|")
                           .append(electricBike.getBatteryLevel())
                           .append("\n");

                } else {

                    content.append("BIKE|CLASSIC|")
                           .append(encode(bike.getId()))
                           .append("\n");
                }
            }
        }

        return content.toString();
    }

   
public List<Station> deserialize(String content)
        throws PersistenceException {

    if (content == null || content.isBlank()) {
        throw new PersistenceException("File content is empty");
    }

    List<Station> stations = new ArrayList<>();
    Station currentStation = null;

    try {
        String[] lines = content.split("\\R");

        for (String line : lines) {

            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split("\\|", -1);

            if (parts[0].equals("STATION")) {

                if (parts.length != 3) {
                    throw new PersistenceException(
                            "Invalid station line: " + line);
                }

                String name = decode(parts[1]);
                int capacity = Integer.parseInt(parts[2]);

                if (name.isBlank()) {
                    throw new PersistenceException(
                            "Station name cannot be empty");
                }

                if (capacity <= 0) {
                    throw new PersistenceException(
                            "Station capacity must be positive");
                }

                currentStation = new Station(name, capacity);
                stations.add(currentStation);

            } else if (parts[0].equals("BIKE")) {

                if (currentStation == null) {
                    throw new PersistenceException(
                            "Bike found before any station");
                }

                Bike bike;

                if (parts.length == 3 && parts[1].equals("CLASSIC")) {

                    String id = decode(parts[2]);

                    if (id.isBlank()) {
                        throw new PersistenceException(
                                "Bike ID cannot be empty");
                    }

                    bike = new Bike(id);

                } else if (parts.length == 4
                        && parts[1].equals("ELECTRIC")) {

                    String id = decode(parts[2]);
                    int batteryLevel = Integer.parseInt(parts[3]);

                    if (id.isBlank()) {
                        throw new PersistenceException(
                                "Bike ID cannot be empty");
                    }

                    bike = new ElectricBike(id, batteryLevel);

                } else {
                    throw new PersistenceException(
                            "Invalid bike line: " + line);
                }

                // addBike vérifie notamment la capacité de la station.
                currentStation.addBike(bike);

            } else {
                throw new PersistenceException(
                        "Unknown data type: " + parts[0]);
            }
        }

    } catch (PersistenceException e) {
        throw e;

    } catch (Exception e) {
        throw new PersistenceException(
                "Unable to deserialize station data", e);
    }

    if (stations.isEmpty()) {
        throw new PersistenceException("No station found");
    }

    return stations;
}


    private String encode(String value) throws PersistenceException {

        if (value == null) {
            throw new PersistenceException("Value cannot be null");
        }

        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {

        return new String(
                Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8);
    }
}
