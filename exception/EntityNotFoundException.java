package exception;

// used when looking up a Doctor, Patient, User, or Department by ID and it doesn't exist
public class EntityNotFoundException extends HospitalException {
    private static final long serialVersionUID = 1L; //added to keep code warning-free

    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String entityName, String id) {
        super(entityName + " not found with ID: " + id);
    }
}
