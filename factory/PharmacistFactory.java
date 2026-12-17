package factory;

import model.Pharmacist;
import model.User;

public class PharmacistFactory extends UserFactory {
    @Override
    public User createUser(String id, String name, String username,String password){
        return new Pharmacist(id,name,username,password);
    }
    @Override
    public String getIdPrefix(){
        return "PH";
    }
}
