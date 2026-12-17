package factory;

import model.Doctor;
import model.User;

public class DoctorFactory extends UserFactory {
    @Override
    public User createUser(String id, String name, String username,String password){
        return new Doctor(id,name,username,password);
    }
    public Doctor createDoctor(String id, String name, String username, String password, 
                                String specialty, String departmentId, int slotDuration, double fee){
        return new Doctor(id,name,username,password,specialty,departmentId,slotDuration,fee);
    }

    @Override
    public String getIdPrefix(){
        return "DOC";
    }
}