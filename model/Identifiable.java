package model;

/*
Gives every entity (User, Doctor, Patient, Appointment, Medication, Invoice) a guaranteed getId()
method so the generic file repository can look up or store any model object by its ID 
without knowing what specific class it is.
*/
public interface Identifiable<ID> {
    ID getId();
}
