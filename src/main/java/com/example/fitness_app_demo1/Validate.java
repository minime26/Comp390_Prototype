package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
11/8       Mo          Created class
                       Defined regex strings as attributes for varies User/DailyLog data
                       Added registration specific validation methods


 */

public final class Validate {
    //regex
    public static final String USERNAME_REGEX = "^[a-zA-Z0-9_]{4,20}$";
    public static final String PASS_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\._!$#@&%])" +
                                                       "[\\._!$#@&%a-zA-Z\\d]{8,20}$";
    public static final String NAME_REGEX = "^[a-zA-Z-]+$";

    public static final String uNameMsg = "Username must be 4-20 characters and only contain "+
                                            "letters, numbers and underscores.";
    public static final String passMsg = "Password must be 8–20 characters and include an uppercase letter, " +
                                        "a lowercase letter, a number, and a symbol.";
    public static final String intNum3_REGEX = "\\d{0,3}";    //age, height, etc
    public static final String INT_SUBMIT_REGEX = "\\d{1,3}";   //validate age, submission

    public static final String dblNum4_REGEX = "\\d{0,3}(\\.\\d{0,1})?";  //weight
    public static final String Double_SUBMIT_REGEX = "\\d{1,3}(\\.\\d)?";   //validate weight submission

    public static final String ageMsg = "Must be a valid age and only contain numbers (e.g., 25).";
    public static final String heightMsg = "Height must be entered in whole inches (e.g., 65).";
    public static final String weightMsg = "Weight must be entered in lbs (e.g., 112 or 130.5).";


    //private constructor
    private Validate() {}


    public static boolean isValidUsername(String username) {
        return username != null && username.matches(USERNAME_REGEX);
    }

    public static boolean isValidPassword(String password) {

        return password != null && password.matches(PASS_REGEX);
    }

    public static boolean isValidName(String name) {

        return name != null && name.matches(NAME_REGEX);
    }

    public static boolean isCurrentUser(String username, UserMap map) {

        return map.isUser(username);
    }

    public static boolean isCurrentUser(User user, UserMap map) {
        return map.isUser(user);
    }

    public static boolean isValidAge(int age) {
        return age >= 12;
    }

    public static boolean isValidHeight(int height) {
        return height >= 24 && height <= 84;
    }

    public static boolean isValidWeight(double w) {
        return w >= 50;
    }

    //check if pass == user.pass
    public static boolean authenticate(User user, String password) {
        if (user == null || password == null || password.isBlank()) return false;
        return user.getPassword().equals(password);
    }

    //check if input is numeric - can be parsed to double
    public static boolean isNumeric(String str) {
        if (str == null || str.isBlank()) {
            return false;
        }
        try {
            Double.parseDouble(str.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    //check if input is numeric - can be parsed to int
    public static boolean isInteger(String str) {
        if (str == null || str.isBlank()) {
            return false;
        }
        try {
            Integer.parseInt(str.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

//------------Registration-specific validation--------------------------------------------------------

    // Returns null if valid, or the specific error message if invalid
    public static String validateUsername(String input) {
        if(!isValidUsername(input)) return uNameMsg;
        return null;
    }

    public static String validateAge(String input) {
        if (!isInteger(input)) {
            return ageMsg;
        }
        int age = Integer.parseInt(input.trim());
        if (isValidAge(age)) {
            return ageMsg;
        }
        return null;
    }

    public static String validateHeight(String input) {
        if (!isInteger(input)) {
            return heightMsg;
        }
        int height = Integer.parseInt(input.trim());
        if (isValidHeight(height)) {
            return heightMsg;
        }
        return null;
    }

    public static String validateWeight(String input) {
        if (!isNumeric(input)) {
            return weightMsg;
        }
        double weight = Double.parseDouble(input.trim());
        if (isValidWeight(weight)) {
            return weightMsg;
        }
        return null;
    }



}
