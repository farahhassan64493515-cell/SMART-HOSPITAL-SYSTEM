package service;

import java.time.LocalDate;
import java.util.List;
import model.Patient;

// Interface for patient management (Member 2 - Front Desk).
//The GUI and other members depend on this interface, not on the class (DIP).
public interface IPatientService {

    Patient registerPatient(String name, String phone, String address,
                            LocalDate dateOfBirth, String emergencyContact);

    Patient updatePatient(String patientId, String name, String phone, String address,
                          LocalDate dateOfBirth, String emergencyContact);

    Patient getPatientById(String patientId);

    boolean patientExists(String patientId);

    List<Patient> getAllPatients();

    List<Patient> searchByName(String name);

    List<Patient> searchByPhone(String phone);

    //Searches ID, name and phone at once (used by the Patient Directory search box)
    List<Patient> search(String query);
}