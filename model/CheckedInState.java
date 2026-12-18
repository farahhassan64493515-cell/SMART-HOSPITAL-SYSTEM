package model;

public class CheckedInState implements AppointmentState {

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CHECKED_IN;
    }

    @Override
    public AppointmentState startConsultation() {
        return new InProgressState();
    }
}
