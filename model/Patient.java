
package model;

import java.time.LocalDate;//2002-2-2009

public class Patient {

    // Patient attributes
    private final String patientId;
    private final String name;
    private final String phone;
    private final String address;
    private final LocalDate dateOfBirth;// local date to easily calculate the age of the patient or to make sure it's not in the future 
    private final String emergencyContact;

    // Private constructor: objects are created through the Builder
    private Patient(Builder builder) {
        this.patientId = builder.patientId;
        this.name = builder.name;
        this.phone = builder.phone;
        this.address = builder.address;
        this.dateOfBirth = builder.dateOfBirth;
        this.emergencyContact = builder.emergencyContact;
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

    // Allows creating an updated copy of an existing patient
    public Builder toBuilder() {
        return new Builder()
                .patientId(patientId)
                .name(name)
                .phone(phone)
                .address(address)
                .dateOfBirth(dateOfBirth)
                .emergencyContact(emergencyContact);
    }

    // Builder Design Pattern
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

        // Builds and validates the Patient object
        public Patient build() {

            validate();

            return new Patient(this);
        }

        private void validate() {

            if (isEmpty(patientId) ||
                isEmpty(name) ||
                isEmpty(phone) ||
                isEmpty(address) ||
                dateOfBirth == null ||
                isEmpty(emergencyContact)) {

                throw new IllegalArgumentException(
                        "All patient fields are required."
                );
            }

            if (!isValidPhone(phone)) {
                throw new IllegalArgumentException(
                        "Invalid phone number format."
                );
            }

            if (dateOfBirth.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Date of birth cannot be in the future."
                );
            }
        }

        private boolean isEmpty(String value) {
            return value == null || value.isBlank();
        }

        private boolean isValidPhone(String phone) {

            String normalizedPhone =
                    phone.replaceAll("[\\s().-]", "");

            return normalizedPhone.matches("\\+?[0-9]{7,15}");
        }
    }
}
