package model;

import exception.ValidationException;
import java.io.Serializable;

//State Design Pattern: every appointment status is its own class.
// thats the interface that oragnize it all
// if else violates open closed principle if i want to add another state open for extension closed for modification
//By default, every transition is not allowed. Each state class overrides
//only the transitions that are valid from that state.
//Extends Serializable so an Appointment (which holds a state) can be saved by FileRepository.
//rejects any unallowed transitions
public interface AppointmentState extends Serializable {

    AppointmentStatus getStatus();

    default AppointmentState checkIn() {
        throw new ValidationException("Cannot check in an appointment that is " + getStatus() + ".");
    }

    default AppointmentState startConsultation() {
        throw new ValidationException("Cannot start a consultation for an appointment that is " + getStatus() + ".");
    }

    default AppointmentState complete() {
        throw new ValidationException("Cannot complete an appointment that is " + getStatus() + ".");
    }

    default AppointmentState cancel() {
        throw new ValidationException("Cannot cancel an appointment that is " + getStatus() + ".");
    }

    default AppointmentState markNoShow() {
        throw new ValidationException("Cannot mark as no-show an appointment that is " + getStatus() + ".");
    }
}
