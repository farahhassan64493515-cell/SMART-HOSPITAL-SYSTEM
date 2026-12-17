package exception;

//used by the Security Proxy when a user tries to perform an action their Role does not allow
public class UnauthorizedAccessException extends HospitalException {
    private static final long serialVersionUID = 1L;  //added to keep code warning-free

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
