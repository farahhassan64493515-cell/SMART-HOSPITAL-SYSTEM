package model;

public class InProgressState implements AppointmentState {

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.IN_PROGRESS;
    }

    @Override
    public AppointmentState complete() {
        return new CompletedState();
    }
}
