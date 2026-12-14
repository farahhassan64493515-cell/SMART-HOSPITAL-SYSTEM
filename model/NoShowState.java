package model;

public class NoShowState implements AppointmentState {

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.NO_SHOW;
    }
}
