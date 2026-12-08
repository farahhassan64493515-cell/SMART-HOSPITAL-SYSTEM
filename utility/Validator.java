package utility;

import java.time.LocalTime;

import model.Role;

public class Validator {

    private Validator() {} //because this is a utility class, we don't want to instantiate it

    public static boolean isEmpty(String str) { //use to ensure required fields are not empty or null
        return str == null || str.trim().isEmpty();
    }  

    public static boolean isValidInteger(String str){
        if(isEmpty(str))
            return false;
        
        try{
            int num = Integer.parseInt(str.trim());
            return true;
        }catch (NumberFormatException _) {
            return false;
        }
    }

    //needed for checking appointment slot durations
    public static boolean isPositiveInteger(int num){
        return num>0;
    }
    public static boolean isPositiveInteger(String numStr){
        if(isEmpty(numStr)){
            return false;
        }

        try{
            int num=Integer.parseInt(numStr.trim());
            return isPositiveInteger(num);
        } catch (NumberFormatException _) {
            return false;
        }
    }

    public static boolean isValidAge(int age) {
        return age >= 0 && age<=135;//maximum limit is a design choice, to avoid accidentally entering high incorrect values for age
    }
    public static boolean isValidAge(String ageStr) {
        if (isEmpty(ageStr)) {
            return false;
        }

        try { //here .trim() is used because unlike .parseDouble(), .parseInt() does not ignore leading and trailing whitespaces
            int age = Integer.parseInt(ageStr.trim()); //returns 'number format exception' if the string is not a valid integer
            return isValidAge(age);
        } catch (NumberFormatException _) {
            return false;
        }
    }

    //used with money
    public static boolean isNonNegativeDouble(double doub) { //non-negative (zero accepted)
        return Double.isFinite(doub)&&doub >= 0;
    }
    public static boolean isNonNegativeDouble(String doubStr) {
        if (isEmpty(doubStr)) {
            return false;
        }

        try {
            double doub = Double.parseDouble(doubStr); //returns 'number format exception' if the string is not a valid double
            return isNonNegativeDouble(doub);
        } catch (NumberFormatException _) {
            return false;
        }
    }

    //used with money
    public static boolean isPositiveDouble(double doub) { //positive only (zero not accepted)
        return Double.isFinite(doub)&&doub > 0;
    }
    public static boolean isPositiveDouble(String doubStr) {
        if (isEmpty(doubStr)) {
            return false;
        }

        try {
            double doub = Double.parseDouble(doubStr); 
            return isPositiveDouble(doub);
        } catch (NumberFormatException _) {
            return false;
        }
    }


    //assuming we will use the time module, not have them as integers/doubles
    public static boolean isValidTimeRange(LocalTime start, LocalTime end){
        return (start!=null)&&(end!=null)&&(start.isBefore(end));
    }


    //username must not be empty and must contain no whatespace characters
    public static boolean isValidUsername(String str){
        return !(isEmpty(str) || str.chars().anyMatch(Character::isWhitespace));
    }

    //password must not be empty and must contain no whatespace characters
    // and it must be at least 8 characters
    public static boolean isValidPassword(String str){
        return !(isEmpty(str) || str.chars().anyMatch(Character::isWhitespace)) && str.length()>=8;
    }

    
    public static boolean isValidDepartment(String dep){
        return !(isEmpty(dep) || dep.equalsIgnoreCase("-- Select Department --"));
    }

    
    public static boolean isValidRole(Role role){
        return role!=null;
    }
    public static boolean isValidRole(String roleStr){
        if(isEmpty(roleStr) || roleStr.equalsIgnoreCase("-- Select Role --")){
            return false;
        }
        for(Role r: Role.values()){
            if(r.name().equalsIgnoreCase(roleStr.trim())){
                return true;
            }
        }
        return false;
    }

}
