

package model;

public class BookedState implements AppointmentState {

    @Override
    // Override means it's allowed. To either cancel check-in or mark no-show if the appointment is booked 
    public AppointmentStatus getStatus() {
        return AppointmentStatus.BOOKED;
    }

    @Override
    public AppointmentState checkIn() {
        return new CheckedInState();
    }

    @Override
    public AppointmentState cancel() {
        return new CancelledState();
    }

    @Override
    public AppointmentState markNoShow() {
        return new NoShowState();
    }
}
