package rs.reza.pub.loading_native_library;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static Logger LOGGER = Logging.setupLogger(Main.class);

    public static void main(String[] args) throws Throwable {
        var applicationArgs = ApplicationArgs.parseArgs(args);

        if (applicationArgs.libraryPath().isEmpty()) {
            exitAfter(applicationArgs.sleep().orElseThrow());
            return;
        }

        try (var arena = Arena.ofConfined()) {
            var libraryPath = applicationArgs.libraryPath().get();
            var methodName = applicationArgs.methodName().get();

            var libCSymbolLookup = new LibraryLookup(arena, libraryPath);
            var downCallHandle = libCSymbolLookup.findDownCallHandle(
                methodName,
                FunctionDescriptor.ofVoid()
            );
            info(String.format("Successfully loaded method: %s", methodName));

            info(
                String.format(
                    "executing %s()",
                    methodName
                )
            );
            downCallHandle.invoke();
            exitAfter(applicationArgs.sleep().get());
        }
    }

    private static void exitAfter(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            err("main thread interrupted", e);
        }
    }

    private static void err(String message, Throwable cause) {
        LOGGER.log(Level.SEVERE, message, cause);
    }

    private static void info(String message) {
        LOGGER.log(Level.FINE, message);
    }
}
