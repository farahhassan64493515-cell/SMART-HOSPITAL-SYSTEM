package exception;

//used when data breaks a business rule
public class ValidationException extends HospitalException {
    private static final long serialVersionUID = 1L;  //added to keep code warning-free

    public ValidationException(String message) {
        super(message);
    }
}
