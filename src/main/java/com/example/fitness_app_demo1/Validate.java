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
    private static final String USERNAME_REGEX = "^[a-zA-Z0-9_]{4,20}$";
    private static final String PASS_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[\\._!$#@&%])" +
                                                       "[\\._!$#@&%a-zA-Z\\d]{8,20}$";
    private static final String NAME_REGEX = "^[a-zA-Z-]+$";



    //private constructor
    private Validate() {}

//Registration validator-------------------------
    public boolean isRegValid(String username) {
        if (username)
    }

}
