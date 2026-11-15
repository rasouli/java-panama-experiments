package rs.pub.reza.panama.errorhandling;

import rs.pub.reza.panama.errorhandling.exceptions.*;

import java.lang.foreign.MemorySegment;
import java.lang.invoke.VarHandle;

public class INotifyErrorHelpers {
    private final static int EBADF = 9;
    private final static int EINVAL = 22;


    public static int failForReturnCode(int returnCode) {
        switch (returnCode) {
            case -1:
                throw new INotifyOperationException();
            case 0:
                return returnCode;
            default:
                throw new UnexpectedReturnCodeException(returnCode);
        }
    }


    public static int enrichINotifyBaseExceptionsReadingErrNo(INotifyBaseException ex, VarHandle errNoVarHandle, MemorySegment capturedErrNo) {
        var errNo = (int) errNoVarHandle.get(capturedErrNo, 0L);

        var cause = switch (errNo) {
            case EBADF -> new InvalidFileDescriptorException("Invalid fd");
            case EINVAL -> new InvalidWatchDescriptorException("Invalid wd");
            default -> new UnknownErrorNoException(errNo);
        };

        ex.initCause(cause);
        throw ex;
    }
}
