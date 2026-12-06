package com.example.fitness_app_demo1;
import java.util.*;
//validation for registration


public class Validation{

    public static void checkPassword(String password){
        if(password == null || !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[.*@#$%^&+=])[a-zA-Z0-9.*@#$%^&+=]{8,20}$")){
            throw new IllegalArgumentException(" Password must include at least one digit,  a lower case letter,  an uppercase letter; a special character, at least 8 - 19 characters ");
        }
    }

    public static void checkUsername(String username){
        if(username == null || !username.matches("^[a-zA-Z0-9 _]+")){
            throw new IllegalArgumentException("Invalid username");
        }
    }
    

    public static void checkGender(String gender){
        if(gender == null || !List.of("male", "female", "prefer not to answer").contains(gender.toLowerCase().trim())){
            throw new IllegalArgumentException("Invalid gender option.");
        }
    }

    public static void checkName(String name){
        if(name == null || !name.matches("[a-zA-Z -]+")){
            throw new IllegalArgumentException("Name must only consist of letters");
        }
    }

    public static void checkAge(String age){
        int a;
        try{
            a = Integer.parseInt(age);
        }catch(Exception e){
            throw new IllegalArgumentException("invalid age");
        }
        if(a < 12 || a > 99){
            throw new IllegalArgumentException("Must a valid age older than 11");
        }
    }

    public static int checkHeight(String height){
        int h;
        try{
            h = Integer.parseInt(height);
        }catch(Exception e){
            throw new IllegalArgumentException("invalid height");
        }
        if(h < 36){
            throw new IllegalArgumentException("Must be a valid height greater than 3 feet");
        }
        return h;
    }

    public static double checkWeight(String weight){
        double w;
        try{
            w = Double.parseDouble(weight);
        }catch(Exception e){
            throw new IllegalArgumentException("invalid weight");
        }
        if(w < 0){
            throw new IllegalArgumentException("Weight must be positive");
        }
        return w;
    }

}



