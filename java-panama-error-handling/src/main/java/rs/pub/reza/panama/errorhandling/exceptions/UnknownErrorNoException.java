package rs.pub.reza.panama.errorhandling.exceptions;

public class UnknownErrorNoException extends INotifyBaseException {
    private int errorNo;

    public UnknownErrorNoException(int errNo) {
        this.errorNo = errNo;
        super(String.format("Unknown error no: %d", errNo));
    }


    public int errorNo() {
        return errorNo;
    }
}
