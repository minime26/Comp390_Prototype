package com.example.fitness_app_demo1;

//password hashing
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
//hash comparison method
import java.security.MessageDigest;
//generate random digits for security
import java.security.SecureRandom;
//turn hash into text so they are storable in database
import java.util.Base64;



public class passwordHash {
    //hash password method
    public static String hash(String password){
        byte[] salt = new byte[16]; //salt generates 16 random bytes
        new SecureRandom().nextBytes(salt);

    //mixes password and salt with hash function, gets back 32 bytes of scrambled output
        byte[] hash = pbkdf2(password, salt); 

    //converts salt and hash to strings and joins them with :
    //this is to be saved into the database
        return Base64.getEncoder().encodeToString(salt) + ":" + 
                Base64.getEncoder().encodeToString(hash);

    }

    public static boolean checkHash(String password, String stored){
        //check if password matched hashed stored password in db
        String[] parts = stored.split(":");//splits string from salt and hash
        //converts salt and hash from text to bytes
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        //compare by hashing the newly entered password with the already stored hashed password
        //MessageDigest compares both hashes in constant time
        return MessageDigest.isEqual(expected, pbkdf2(password, salt));
    }

    private static byte[] pbkdf2(String password, byte[] salt){
        try{
            //pbkdf2() is the actual hashing
            //password.toCharArray() is the password
            //salt is the random salt
            //310_000 is the iteration count which slows the alg down
            //256 is the length in bits of 32 bytes
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 310_000, 256);
            //picks PBKDF2 algorithm to hash 
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();

        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }
}
