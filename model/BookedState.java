

package model;

public class BookedState implements AppointmentState {

    @Override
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
