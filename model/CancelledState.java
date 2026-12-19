package model;
//Cancelled by default will not allow any other state to come after. 
public class CancelledState implements AppointmentState {

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CANCELLED;
    }
}
