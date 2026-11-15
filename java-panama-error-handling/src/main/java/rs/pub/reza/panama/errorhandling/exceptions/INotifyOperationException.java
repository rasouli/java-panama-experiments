package rs.pub.reza.panama.errorhandling.exceptions;

public class INotifyOperationException extends INotifyBaseException {
    public INotifyOperationException(String message) {
        super(message);
    }

    public INotifyOperationException() {
        super("Inotify operation failed");
    }
}
