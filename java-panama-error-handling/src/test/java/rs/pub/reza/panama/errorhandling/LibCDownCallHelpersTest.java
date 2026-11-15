package rs.pub.reza.panama.errorhandling;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rs.pub.reza.panama.errorhandling.exceptions.INotifyOperationException;
import rs.pub.reza.panama.errorhandling.exceptions.InvalidFileDescriptorException;
import rs.pub.reza.panama.errorhandling.exceptions.InvalidWatchDescriptorException;
import rs.pub.reza.panama.errorhandling.exceptions.UnexpectedReturnCodeException;

import java.lang.foreign.*;

import static org.junit.jupiter.api.Assertions.*;


class LibCDownCallHelpersTest {


    @DisplayName("Basic error handling by checking the return value of downcall handle")
    @Test
    public void checkingReturnValueForErrors() {
        try (var arena = Arena.ofConfined()) {
            // GIVEN
            var libCHelpers = new LibCDownCallHelpers(arena);
            var inotifyRmWatchFunctionDescriptor = FunctionDescriptor.of(
                    ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT
            );

            var inotifyRmWatchHandler = assertDoesNotThrow(() ->
                    libCHelpers.findDownCallHandle("inotify_rm_watch", inotifyRmWatchFunctionDescriptor)
            );

            // THEN
            assertThrows(INotifyOperationException.class, () -> {
                ErrorHandlingDemo.checkTheReturnValueOfDownCallAndThrowException(inotifyRmWatchHandler);
            });
        }
    }

    @DisplayName("Check the Return using MethodHandle::filterReturnValue")
    @Test
    public void checkingReturnValueForErrorsUsingFilterReturnValue() {
        try (var arena = Arena.ofConfined()) {
            // GIVEN
            var libCHelpers = new LibCDownCallHelpers(arena);
            var inotifyRmWatchFunctionDescriptor = FunctionDescriptor.of(
                    ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT
            );

            var inotifyRmWatchHandler = assertDoesNotThrow(() ->
                    libCHelpers.findDownCallHandle("inotify_rm_watch", inotifyRmWatchFunctionDescriptor)
            );

            // THEN
            assertThrows(INotifyOperationException.class, () -> {
                ErrorHandlingDemo.checkTheReturnValueUsingFilterReturnValue(inotifyRmWatchHandler);
            });
        }
    }

    @DisplayName("Using Linker.Option::captureCallState")
    @Test
    public void checkingErrorNoUsingCaptureCallState() {
        try (var arena = Arena.ofConfined()) {
            // GIVEN
            var libCHelpers = new LibCDownCallHelpers(arena);

            var captureErrNoDuringExecutionLinkerOption = Linker.Option.captureCallState("errno");
            var captureErrNoMemoryLayout = Linker.Option.captureStateLayout();
            var captureErrNoMemorySegment = arena.allocate(captureErrNoMemoryLayout);


            var inotifyRmWatchFunctionDescriptor = FunctionDescriptor.of(
                    ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT
            );

            var inotifyRmWatchHandler = assertDoesNotThrow(() ->
                    libCHelpers.findDownCallHandleWithLinkerOptions("inotify_rm_watch",
                            inotifyRmWatchFunctionDescriptor,
                            captureErrNoDuringExecutionLinkerOption)
            );

            // THEN
            var exception = assertThrows(INotifyOperationException.class, () -> {
                ErrorHandlingDemo.checkTheReturnValueAndReadErrorNoForEnrichingExceptionDetails(inotifyRmWatchHandler, captureErrNoMemoryLayout, captureErrNoMemorySegment);
            });

            assertNotNull(exception.getCause());
            assertInstanceOf(InvalidFileDescriptorException.class, exception.getCause());
        }
    }




}