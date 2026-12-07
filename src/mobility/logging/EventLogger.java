package mobility.logging;

import java.io.IOException;

public interface EventLogger {

    void logInfo(String message) throws IOException;

    void logError(String message) throws IOException;
}