package factory;

import model.Doctor;
import model.User;

public class DoctorFactory extends UserFactory {
    @Override
    public User createUser(String id, String name, String username,String password){
        return new Doctor(id,name,username,password);
    }
    @Override
    public String getIdPrefix(){
        return "DOC";
    }
}