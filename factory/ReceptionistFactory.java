package factory;

import model.Receptionist;
import model.User;

public class ReceptionistFactory extends UserFactory {
    @Override
    public User createUser(String id, String name, String username,String password){
        return new Receptionist(id,name,username,password);
    }
    @Override
    public String getIdPrefix(){
        return "REC";
    }
}
