package rs.reza.pub.loading_native_library;

import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Logging {

    public static Logger setupLogger(Class<?> clazz) {
        var logger = Logger.getLogger(clazz.getCanonicalName());
        var consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.ALL);
        logger.addHandler(consoleHandler);
        logger.setLevel(Level.ALL);
        logger.setUseParentHandlers(false);
        return logger;
    }
}
