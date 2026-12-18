package model;

public interface AppointmentState {

    AppointmentStatus getStatus();

    default AppointmentState checkIn() {
        throw new IllegalStateException(
                "Cannot check in from state: " + getStatus()
        );
    }

    default AppointmentState startConsultation() {
        throw new IllegalStateException(
                "Cannot start consultation from state: " + getStatus()
        );
    }

    default AppointmentState complete() {
        throw new IllegalStateException(
                "Cannot complete appointment from state: " + getStatus()
        );
    }

    default AppointmentState cancel() {
        throw new IllegalStateException(
                "Cannot cancel appointment from state: " + getStatus()
        );
    }

    default AppointmentState markNoShow() {
        throw new IllegalStateException(
                "Cannot mark as no-show from state: " + getStatus()
        );
    }
}
