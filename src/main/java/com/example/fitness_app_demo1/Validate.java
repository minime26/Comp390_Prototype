package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
11/8       Mo          Created class
                       Defined regex strings as attributes for varies User/DailyLog data


 */

public final class Validate {
    //regex
    public static final String USERNAME_REGEX = "^[a-zA-Z0-9_]{4,20}$";
    public static final String PASS_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\._!$#@&%])" +
                                                       "[\\._!$#@&%a-zA-Z\\d]{8,20}$";
    public static final String NAME_REGEX = "^[a-zA-Z-]+$";

    public static final String passMsg = "Password must be between 8 and 20 " +
                                        "characters, and contain one small letter, " +
                                        "one capital letter, a number, and a special character.";



    //private constructor
    private Validate() {}


    public static boolean validUsername(String username) {
        return username != null && username.matches(USERNAME_REGEX);
    }

    public static boolean validPassword(String password) {
        return password != null && password.matches(PASS_REGEX);
    }

    public static boolean validName(String name) {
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
        return user.getPassword().equals(password);
    }






}
