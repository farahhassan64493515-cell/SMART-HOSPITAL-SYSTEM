package model;

import exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDate;
import utility.Validator;

public class Patient implements Identifiable<String>, Serializable {

    private static final long serialVersionUID = 1L;

    //Patient attributes
    private final String patientId;
    private final String name;
    private final String phone;
    private final String address;
    private final LocalDate dateOfBirth; //LocalDate makes it easy to calculate age and block future dates
    private final String emergencyContact;
    // final cuz once object is craeted can't be changed unless by using update

    //Private constructor: objects are created only through the Builder
    //why builder? because the appts and patients have a lot of features some of them may be optional and need validation
    // it validates before it create the object
    //readability and mainly to not switch when typing between parameters 
    //TO BUILDER IS THE ONLY WAY TO UPDATE THE PATIENT INFORMATION IT CREATES  a new one with old info
    //only created through a builder
    
    private Patient(Builder builder) {
        this.patientId = builder.patientId.trim();
        this.name = builder.name.trim();
        this.phone = builder.phone.trim();
        this.address = builder.address.trim();
        this.dateOfBirth = builder.dateOfBirth;
        this.emergencyContact = builder.emergencyContact.trim();// if sth was not added would be set to null
    }

    //Required by Identifiable so FileRepository can store patients by ID
    @Override
    public String getId() {
        return patientId;
    }

    // Getters
    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public int getAge() {
        return java.time.Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    //Phone with spaces, dashes, dots and brackets removed (used for duplicate checks)
    public String getNormalizedPhone() {
        return phone.replaceAll("[\\s().-]", "");
    }

    //Creates a builder holding this patient's data, used to edit a patient
    public Builder toBuilder() {
        return new Builder()
                .patientId(patientId)
                .name(name)
                .phone(phone)
                .address(address)
                .dateOfBirth(dateOfBirth)
                .emergencyContact(emergencyContact);
    }

    @Override
    public String toString() {
        return patientId + " - " + name; //for dropdown menus in the GUI
    }

    //Builder Design Pattern
    public static class Builder {

        private String patientId;
        private String name;
        private String phone;
        private String address;
        private LocalDate dateOfBirth;
        private String emergencyContact;

        public Builder patientId(String patientId) {
            this.patientId = patientId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder dateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }

        public Builder emergencyContact(String emergencyContact) {
            this.emergencyContact = emergencyContact;
            return this;
        }

        // Validates and builds the Patient object
        public Patient build() {
            validate();
            return new Patient(this);
        }

        private void validate() {
            if (Validator.isEmpty(patientId)) {
                throw new ValidationException("Patient ID is required.");
            }
            if (Validator.isEmpty(name)) {
                throw new ValidationException("Patient name is required.");
            }
            if (Validator.isEmpty(phone)) {
                throw new ValidationException("Phone number is required.");
            }
            if (!isValidPhone(phone)) {
                throw new ValidationException("Invalid phone number format (7-15 digits, optional +).");
            }
            if (Validator.isEmpty(address)) {
                throw new ValidationException("Address is required.");
            }
            if (dateOfBirth == null) {
                throw new ValidationException("Date of birth is required.");
            }
            if (dateOfBirth.isAfter(LocalDate.now())) {
                throw new ValidationException("Date of birth cannot be in the future.");
            }
            if (Validator.isEmpty(emergencyContact)) {
                throw new ValidationException("Emergency contact is required.");
            }
        }

        private boolean isValidPhone(String phone) {
            String normalizedPhone = phone.replaceAll("[\\s().-]", "");
            return normalizedPhone.matches("\\+?[0-9]{7,15}");
        }
    }
}
