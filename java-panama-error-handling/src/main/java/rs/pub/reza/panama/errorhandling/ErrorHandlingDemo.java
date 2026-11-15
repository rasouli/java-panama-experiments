package rs.pub.reza.panama.errorhandling;

import rs.pub.reza.panama.errorhandling.exceptions.*;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.function.IntUnaryOperator;

public class ErrorHandlingDemo {

    public static void checkTheReturnValueOfDownCallAndThrowException(MethodHandle inotifyRmWatch) throws Throwable {
        var returnCode = (int) inotifyRmWatch.invoke(Integer.MAX_VALUE, Integer.MAX_VALUE);
        if (returnCode == -1) {
            throw new INotifyOperationException("operation failed");
        }
    }


    public static void checkTheReturnValueUsingFilterReturnValue(MethodHandle inotifyRmWatch) throws Throwable {
        var filterReturnValueHandler = MethodHandles.
                lookup()
                .findStatic(INotifyErrorHelpers.class,
                        "failForReturnCode",
                        MethodType.methodType(int.class, int.class)
                );

        var decoratedRmWatchHandler = MethodHandles.filterReturnValue(inotifyRmWatch, filterReturnValueHandler);

        decoratedRmWatchHandler.invoke(Integer.MAX_VALUE, Integer.MIN_VALUE);
    }


    public static void checkTheReturnValueAndReadErrorNoForEnrichingExceptionDetails(MethodHandle inotifyRmWatchHandler, StructLayout captureErrNoMemoryLayout, MemorySegment captureErrNoMemorySegment) throws Throwable {
        // 1. The method handler now requires the memory segment to be provided for
        // capturing the state of errno variable.
        // we provide this argument via MethodHandle so the signature of invocation looks same as before:
        // (int, int)int
        var decoratedHandler = provideMethodHandleArgument(
                inotifyRmWatchHandler,
                0,
                captureErrNoMemorySegment
        );

        // 2. convert return code to exception
        var filterReturnValueHandler = findStaticMethodHandle(INotifyErrorHelpers.class,
                "failForReturnCode",
                MethodType.methodType(int.class, int.class)
        );

        decoratedHandler = MethodHandles
                .filterReturnValue(decoratedHandler, filterReturnValueHandler);


        // 3. Setup the exception handler and provide the memory dependency to be able to read
        // the errno when an exception is thrown by "failForReturnCode".
        var exceptionEnrichHandler = findStaticMethodHandle(INotifyErrorHelpers.class,
                "enrichINotifyBaseExceptionsReadingErrNo",
                MethodType.methodType(int.class,
                        INotifyBaseException.class,
                        VarHandle.class,
                        MemorySegment.class
                )
        );

        var errNoVarHandle = captureErrNoMemoryLayout.varHandle(
                MemoryLayout.PathElement.groupElement("errno")
        );

        // provide the VarHandle and memory segment that is required by the
        // exception enrichment method.
        exceptionEnrichHandler = provideMethodHandleArgument(
                exceptionEnrichHandler,
                1,
                errNoVarHandle,
                captureErrNoMemorySegment
        );

        // register the enricher handler method with its dependencies provided as a
        // exception try-catch block on the decorated rm watch handler.
        decoratedHandler = MethodHandles
                .catchException(decoratedHandler, INotifyBaseException.class, exceptionEnrichHandler);


        decoratedHandler.invoke(Integer.MAX_VALUE, Integer.MIN_VALUE);
    }

    private static MethodHandle findStaticMethodHandle(Class<?> clazz, String name, MethodType mt) throws NoSuchMethodException, IllegalAccessException {
        return MethodHandles.lookup()
                .findStatic(clazz, name, mt);
    }

    private static MethodHandle provideMethodHandleArgument(MethodHandle handle, int pos, Object... args) {
        return MethodHandles.insertArguments(
                handle,
                pos,
                args
        );
    }
}
