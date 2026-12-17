package exception;

public class HospitalException extends RuntimeException {
    private static final long serialVersionUID = 1L; //added to keep code warning-free

    public HospitalException(String message) {
        super(message);
    }

    //need this 2nd constructor so we can wrap IOException
    public HospitalException(String message, Throwable cause) {
        super(message, cause);
    }
}