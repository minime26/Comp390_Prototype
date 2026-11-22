package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/25       Mo          Created class
10/26       Mo          Added accessors and mutators
11/16       Mo          Added validation-specific methods to assist with user-registration

 */

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    //Attributes
    UserMap userMap = new UserMap();        //New map<String, user>


//Constructor - **Empty for now
    public UserManager() {

    }




//---------Access methods------------------------
    public User getUser(String username) { //get user if username matches one
        if (username == null)
            throw new IllegalArgumentException("Username cannot be null.");
        User user = userMap.getUser(username);
        if(user == null)
            throw new IllegalArgumentException("Username does not exist.");
        return user;       //Return user
    }



    public ArrayList<DailyLog> getLogs(User user, LocalDate date) { //get logs from the date
        if (user == null || date == null)       //Check null
            throw new IllegalArgumentException("User and date cannot be null.");
        ArrayList<DailyLog> logs = (ArrayList<DailyLog>) user.getLogs(date);
        if (logs.isEmpty())     //Check if any saved logs for the date
            throw new IllegalArgumentException("No logs for the specified date.");
        return logs;
    }

    public ArrayList<DailyLog> getLogs(User user) { //get all logs for the user
        if (user == null)
            throw new IllegalArgumentException("User cannot be null.");
        ArrayList<DailyLog> logs = (ArrayList<DailyLog>) user.getLogs();
        if (logs.isEmpty())     //Check if any saved logs for the date
            throw new IllegalArgumentException("No logs saved on the account.");
        return logs;
    }

    public List<String> getUserNames() {
        ArrayList<String> usernames = (ArrayList<String>) userMap.getUsersnameList();
        if (usernames.isEmpty())
            throw new IllegalArgumentException("There are currently no registered users.");
        return usernames;
    }

    public ArrayList<User> getAllUsers() {     //get all users
        ArrayList<User> users = (ArrayList<User>) userMap.getUserList();
        if (users.isEmpty())
            throw new IllegalArgumentException("There are currently no registered users.");   //Chcek for empty list
        return users;       //Return a list containing all registered users
    }

//---------------Mutators----------------------------------

    public User add(String username, User user) {
        if(!isCurrentUser(user))    //check if user object exists
            throw new IllegalArgumentException("User already exists.");
        if(!userMap.add(username, user))
            throw new IllegalArgumentException("The username is not available.");
        return user;
    }

    public User add(User user) {
        return add(user.getUserName(), user);
    }

    public User remove(String username) throws IllegalArgumentException{   //from getUser
        User user = userMap.remove(username);
        if (user==null)
            throw new IllegalArgumentException("The username does not exist.");
        return user;
    }

    public User remove(User user) {
        User u = userMap.remove(user);
        if (u == null)
            throw new IllegalArgumentException("The user does not exist.");
        return u;
    }

    //add a log for user
    public void addLog(DailyLog log, User user) {
        //check log isnt null, log -> user, and user exists in map
        if (log == null || !log.getUser().equals(user) || !isCurrentUser(user))
            throw new IllegalArgumentException("Invalid log or user.");
        user.addLog(log);
    }

    //change a password
    public boolean changePassword(User user, String password) {
        if (!isCurrentUser(user))
            throw new IllegalArgumentException("User does not exist.");
        if  (!Validate.isValidPassword(password))     //if it doesnt meet criteria, return false
            return false;
        user.setPassword(password);             //Otherwise, set password and return true
        return true;
    }









//---------Validation Methods--------------------------------------------------------------------
    public boolean isCurrentUser(String username) {    //Checks if username is registered
        if (username == null)
            throw new IllegalArgumentException("Username cannot be null.");
        return Validate.isCurrentUser(username, userMap);
    }

    public boolean isCurrentUser(User user) {   //Check if user is registered
        if (user == null)
            throw new IllegalArgumentException("User cannot be null.");
        return Validate.isCurrentUser(user, userMap);
    }

//Login--------------------------------------------------------------------
    // Authenticate username | password - return null on fail
    public User authenticate(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return null;
        }

        try {
            User user = getUser(username);
            return Validate.authenticate(user, password) ? user : null; //return user on success
        } catch (IllegalArgumentException e) {
            return null;
        }
    }


//Registration--------------------------------------------------------------------
    public String validateUsername(String username) {
        String error = Validate.validateUsername(username);
        if(error != null)                                        //return error msg if not valid
            return error;
        if(Validate.isCurrentUser(username, userMap))
            return "The username is not available.";
        return null;                                            //return null if validation passed

    }
    public String validatePassword(String password) {
        if(!Validate.isValidPassword(password))
            return Validate.passMsg;
        return null;                                            //return null if validation passed
    }
    public String validatePassword(String password, String confirmPassword) {   //check if confirm pass matches
        return (password.equals(confirmPassword) ? null : "Password does not match.");
    }
    public String validateName(String name) {
        if (name == null || name.isBlank())
            return "A valid name is required.";
        return (Validate.isValidName(name.trim())
                ? null : "Name can only contain letters and a hyphen (e.g., Mary-Jane");
    }
    public String validateAge(String age) {
        return Validate.validateAge(age);
    }
    public String validateHeight(String height) {
        return Validate.validateHeight(height);
    }
    public String validateWeight(String weight) {
        return Validate.validateWeight(weight);
    }










//---------Helper Methods--------------------------------------------------------------------

    public double calcBmi(User user) {      //return calculated BMI
        if (user == null)       //check for null
            throw new IllegalArgumentException("Invalid user.");
        return Calculator.calcBmi(user.getCurrWeight(), user.getHeight());
    }

    public double calcBmi(DailyLog log) {
        if (log == null)
            throw new IllegalArgumentException("Invalid log.");
        return Calculator.calcBmi(log.getWeight(), log.getUser().getHeight());
    }

    public int calsBurned(DailyLog log) {       //return calories burned
        if (log == null)       //check for null
            throw new IllegalArgumentException("Invalid log.");
        return Calculator.calcCalsBurned(log.getSteps(), log.getWeight());
    }

    //get user's current progress
    public double calcProgress(User user) {
        if (user == null)
            throw new IllegalArgumentException("Invalid user.");
        return Calculator.calcProgress(user.getActiveGoal());
    }




}


