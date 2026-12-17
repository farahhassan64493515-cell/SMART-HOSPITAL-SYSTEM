package utility;

import exception.ValidationException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class PasswordHasher {
    private PasswordHasher(){} //private constructor because this is a utility with static methods only

    public static String hash(String rawPass) {
        if (Validator.isEmpty(rawPass)) {
            throw new ValidationException("Raw password cannot be null or blank.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawPass.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available.", e);
        }
    }

    public static boolean verify(String rawPass, String hashedPass){
        if(Validator.isEmpty(rawPass)||Validator.isEmpty(hashedPass)){
            throw new ValidationException("Raw and Hashed passwords cannot be null or blank.");
        }
        
        String hashed=hash(rawPass);
        return hashedPass.equals(hashed);
    }
}
