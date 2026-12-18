package service;

import exception.EntityNotFoundException;
import exception.ValidationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Patient;
import repository.Repository;
import utility.IdGenerator;
import utility.Validator;

//SRP: this class only manages patients (register, edit, find, search).
//Field rules (phone format, future birth date, empty fields) live in Patient.Builder.
//DIP: depends on the Repository interface, not on FileRepository.
public class PatientService implements IPatientService {

    private static final String ID_PREFIX = "P"; // IDs look like P-101, P-102, ...

    private final Repository<Patient, String> patientRepository;

    public PatientService(Repository<Patient, String> patientRepository) {
        if (patientRepository == null) {
            throw new IllegalArgumentException("Patient repository cannot be null.");
        }
        this.patientRepository = patientRepository;
    }

    @Override
    public Patient registerPatient(String name, String phone, String address,
                                   LocalDate dateOfBirth, String emergencyContact) {
        String newId = IdGenerator.generateNextIDFromEntities(ID_PREFIX, patientRepository.findAll());

        //Builder validates every field and throws ValidationException if something is wrong
        Patient patient = new Patient.Builder()
                .patientId(newId)
                .name(name)
                .phone(phone)
                .address(address)
                .dateOfBirth(dateOfBirth)
                .emergencyContact(emergencyContact)
                .build();

        checkNotDuplicate(patient, null);
        patientRepository.save(patient);
        return patient;
    }

    @Override
    public Patient updatePatient(String patientId, String name, String phone, String address,
                                 LocalDate dateOfBirth, String emergencyContact) {
        Patient existing = getPatientById(patientId);

        //Copy the old patient and change the fields; the ID stays the same
        Patient updated = existing.toBuilder()
                .name(name)
                .phone(phone)
                .address(address)
                .dateOfBirth(dateOfBirth)
                .emergencyContact(emergencyContact)
                .build();

        checkNotDuplicate(updated, existing.getPatientId());//ignore the patient being edited
        patientRepository.save(updated); //save() replaces the old record with the same ID
        return updated;
    }

    @Override
    public Patient getPatientById(String patientId) {
        if (Validator.isEmpty(patientId)) {
            throw new ValidationException("Patient ID cannot be empty.");
        }
        Patient patient = patientRepository.findById(patientId.trim());
        if (patient == null) {
            throw new EntityNotFoundException("Patient", patientId);
        }
        return patient;
    }

    @Override
    public boolean patientExists(String patientId) {
        return !Validator.isEmpty(patientId) && patientRepository.existsById(patientId.trim());
    }

    @Override
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @Override
    public List<Patient> searchByName(String name) {
        List<Patient> results = new ArrayList<>();
        if (Validator.isEmpty(name)) {
            return results;
        }
        String query = name.trim().toLowerCase();
        for (Patient p : patientRepository.findAll()) {
            if (p.getName().toLowerCase().contains(query)) {
                results.add(p);
            }
        }
        return results;
    }

    @Override
    public List<Patient> searchByPhone(String phone) {
        List<Patient> results = new ArrayList<>();
        if (Validator.isEmpty(phone)) {
            return results;
        }
        String query = normalizePhone(phone);
        for (Patient p : patientRepository.findAll()) {
            if (p.getNormalizedPhone().contains(query)) {
                results.add(p);
            }
        }
        return results;
    }

    @Override
    public List<Patient> search(String query) {
        if (Validator.isEmpty(query)) {
            return getAllPatients(); //empty search box shows everyone
        }
        String q = query.trim().toLowerCase();
        String qPhone = normalizePhone(query);
        List<Patient> results = new ArrayList<>();
        for (Patient p : patientRepository.findAll()) {
            boolean matchesId = p.getPatientId().toLowerCase().contains(q);
            boolean matchesName = p.getName().toLowerCase().contains(q);
            boolean matchesPhone = !qPhone.isEmpty() && p.getNormalizedPhone().contains(qPhone);
            if (matchesId || matchesName || matchesPhone) {
                results.add(p);
            }
        }
        return results;
    }

    // A patient is a duplicate if another patient has the same name AND
    // (the same phone OR the same date of birth).
    // Same phone alone is allowed, because family members can share a phone.
    private void checkNotDuplicate(Patient candidate, String ignoreId) {
        for (Patient p : patientRepository.findAll()) {
            if (ignoreId != null && p.getPatientId().equals(ignoreId)) {
                continue;
            }
            boolean sameName = p.getName().equalsIgnoreCase(candidate.getName());
            boolean samePhone = p.getNormalizedPhone().equals(candidate.getNormalizedPhone());
            boolean sameBirthDate = p.getDateOfBirth().equals(candidate.getDateOfBirth());
            if (sameName && (samePhone || sameBirthDate)) {
                throw new ValidationException(
                        "This patient is already registered (ID: " + p.getPatientId() + ").");
            }
        }
    }

    private String normalizePhone(String phone) {
        return phone.replaceAll("[\\s().+-]", "");
    }
}