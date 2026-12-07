package mobility.logging;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileEventLogger implements EventLogger {

    private final Path path;

    public FileEventLogger(Path path) {
        this.path = path;
    }

    private void write(String level, String message)
            throws IOException {

        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern(
                        "yyyy-MM-dd HH:mm:ss"
                ));

        String line = "[" + timestamp + "] "
                + level + " - " + message;

        Files.writeString(
                path,
                line + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    @Override
    public void logInfo(String message) throws IOException {
        write("INFO", message);
    }

    @Override
    public void logError(String message) throws IOException {
        write("ERROR", message);
    }
}