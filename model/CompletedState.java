package model;

public class CompletedState implements AppointmentState {

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.COMPLETED;
    }
}
