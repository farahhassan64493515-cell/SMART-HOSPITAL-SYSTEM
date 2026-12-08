package exception;

//used inside FileRepository when reading, writing, or renaming a file fails
public class DataPersistenceException extends HospitalException {
    private static final long serialVersionUID = 1L;

    public DataPersistenceException(String message) {
        super(message);
    }

    //need this 2nd constructor so we can wrap IOException
    public DataPersistenceException(String message, Throwable cause) { 
        super(message, cause);
    }
}
