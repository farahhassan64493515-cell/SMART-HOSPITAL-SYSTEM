package exception;

//used by the Security Proxy when a user tries to perform an action their Role does not allow
public class UnauthorizedAccessException extends HospitalException {
    private static final long serialVersionUID = 1L;

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
