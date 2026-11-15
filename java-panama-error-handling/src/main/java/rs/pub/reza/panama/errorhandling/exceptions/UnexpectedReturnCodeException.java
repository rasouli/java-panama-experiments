package rs.pub.reza.panama.errorhandling.exceptions;

public class UnexpectedReturnCodeException extends INotifyBaseException{
    private int code;

    public UnexpectedReturnCodeException(int code) {
        code = code;
        super(String.format("Unexpected return code: %d", code));
    }

    public int code() {
        return code;
    }
}
