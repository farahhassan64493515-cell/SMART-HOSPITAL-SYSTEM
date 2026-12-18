package model;

public class CheckedInState implements AppointmentState {

    private static final long serialVersionUID = 1L;

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CHECKED_IN;
    }

    //Doctor calls the patient in
    @Override
    public AppointmentState startConsultation() {
        return new InProgressState();
    }

    //Patient was checked in but did not respond when called (Member 3's queue)
    @Override
    public AppointmentState markNoShow() {
        return new NoShowState();
    }

    //Patient checked in but left before seeing the doctor
    @Override
    public AppointmentState cancel() {
        return new CancelledState();
    }
}