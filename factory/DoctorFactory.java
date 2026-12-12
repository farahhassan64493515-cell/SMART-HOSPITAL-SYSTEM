package factory;

import model.User;
import model.Doctor;

public class DoctorFactory extends UserFactory {
    @Override
    public User createUser(String id, String name, String username,String password){
        return new Doctor(id,name,username,password);
    }
    @Override
    public String getIdPrefix(){
        return "D";
    }
}