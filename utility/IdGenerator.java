package utility;

import java.util.ArrayList;
import java.util.List;
import model.Identifiable;

public class IdGenerator {
    private IdGenerator(){} //private constructor to avoid instantiating this utility class

    public static String generateNextID(String prefix,List<String> existingIds){
        if(Validator.isEmpty(prefix)){
            throw new IllegalArgumentException("ID prefix cannot be null or blank.");
        }
        int max=100;
        if(existingIds!=null){
            for(String id: existingIds){
                if(id==null) continue;
                int dashIndex = id.lastIndexOf('-');
                if (dashIndex != -1 && dashIndex < id.length() - 1) {
                    String numericPart = id.substring(dashIndex + 1); //exctract substring from after the dash, which is the numerical part of the id
                    if(Validator.isValidInteger(numericPart)){
                        int num = Integer.parseInt(numericPart);
                        if(num>max){max=num;}
                    }
                }
            }
        }
        return prefix.trim().toUpperCase()+"-"+(max+1); 
        //returns IDs in the form "Char-ID"; ex: "P-101" for a patient, "D-101" for a doctor, and so on
    }

    public static <T extends Identifiable<String>> String generateNextIDFromEntities(String prefix, List<T> entities) {
        List<String> ids = new ArrayList<>();
        if (entities != null) {
            for (T entity : entities) {
                if (entity != null) {
                    ids.add(entity.getId());
                }
            }
        }
        return generateNextID(prefix, ids);
    }
}
