package model;

public class CancelledState implements AppointmentState {

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CANCELLED;
    }
}
