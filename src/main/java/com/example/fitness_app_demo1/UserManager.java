package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/25       Mo          Created class
10/26       Mo          Added accessors and mutators
11/16       Mo          Added validation-specific methods to assist with user-registration
12/6        Mo          Added functionality to save goal/log to db and sync with UI

 */

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class UserManager {
    //Attributes
    UserMap userMap = new UserMap();        //New map<String, user>

    private Database db;


//Constructor - **Empty for now
    public UserManager() {}

    public UserManager(Database db) {
        if (db == null)
            throw new IllegalArgumentException("Invalid Database reference.");
        this.db = db;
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
    public String validateSecurityAnswer(String ans) {
        if (ans == null || ans.isBlank())
            return "A valid answer must be provided.";
        return null;

    }



//---------------Database specific methods------------------------------------------

    //==Registraion===

    //check if username is available - returns null
    public String validateUsernameDb(String username) {
        String error = Validate.validateUsername(username);
        if(error != null)                                        //return error msg if not valid
            return error;
        String er = "Unable to verify username.";
        try (Connection c = db.getConnection()) {
            if(UserQueries.isCurrentUser(c, username))
                return er;
            return null;                                            //return null if validation passed
        }
        catch (SQLException e) {
            System.err.println("Exception: " + e.getMessage());
            return er;
        }
    }
    //add user to db
    public User addUserDb(User user) {
        if (user == null) return null;
        Goal goal = user.getActiveGoal();
        try (Connection c = db.getConnection()) {
            UserQueries.insertUser(c, user);
            GoalQueries.insertGoal(c, goal);
        }
        catch (SQLException e) {
            System.err.println("Exception: " + e.getMessage());
            return null;        //return null if unsuccessful
        }
        return user;    //return user
    }




//===Login================

    // Authenticate username | password - return null on fail
    public User authenticateDb(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return null;
        }

        try (Connection c = db.getConnection()) {
            boolean match = UserQueries.validatePass(c, username, password);
            if (!match) return null;        //return null if not a match
            return loadUserInfo(c, username);

        }
        catch (SQLException e) {
            System.err.println("Exception: " + e.getMessage());
            return null;        //return null if unsuccessful
        }
    }

    //-----Password Recovery--------

    public boolean validateRecoveryAnswers(String username, String a1, String a2, String a3) {
        try (Connection c = db.getConnection()) {
            if (UserQueries.validateRecoveryAns(c, username, a1,a2,a3)) return true;
        }
        catch (SQLException e) {
            System.err.println("Exception: " + e.getMessage());
            return false;        //return false if failed
        }
        return false;       //return false if verification failed
    }

    public boolean updatePassword(String username, String password) {
        if (username == null || username.isBlank() ||
                password == null || password.isBlank())
            return false;

        try (Connection c = db.getConnection()) {
            return UserQueries.updatePassword(c, username, password);
        }
        catch (SQLException e) {
            System.err.println("Exception: " + e.getMessage());
            return false;        //return false if failed
        }
    }


//====Dashboard=======

    //add log
    public String addLogToDb(DailyLog log) {
        if (log == null) return "Invalid log.";
        User user = log.getUser();
        Goal goal = user.getActiveGoal();
        boolean updateuser, updategoal;

        try (Connection c = db.getConnection()) {
            String s = addLogDb(c, log);
            if (s != null) return s;        //return s if not successful

            user.addLog(log);      //add log to user

            updateuser = UserQueries.updateUser(c, user);        //update user's current weight in db
            updategoal = GoalQueries.updateGoal(c, goal);

            if (!updategoal || !updateuser)
                return "Unexpected error has occured. Please try again.";   //return err on failure

        } catch (Exception e) {
            System.err.println("Exception: " + e.getMessage());
            return "Unexpected error has occured. Please try again.";   //return err on failure
        }
        return null;        //return null on success
    }
    //add goal to user and db
    public String addGoaToDb(Goal goal) {
        if (goal == null) return "Invalid goal.";
        User user = goal.getUser();
        user.setNewGoal(goal);
        try (Connection c = db.getConnection()) {       //insert into db
            GoalQueries.insertGoal(c, goal);
        }
        catch (SQLException e) {
            System.err.println("Exception: " + e.getMessage());
            return "Unexpected error has occurred. Please try again.";  //return err on failure
        }
        return null;    //return null on success
    }







//---------Helper Methods--------------------------------------------------------------------

    //load user info from db
    public static User loadUserInfo(Connection c, String username) {
        if (username == null) return null;

        try {
            User user = UserQueries.getUser(c, username);           //get user object
            if (user == null) return null;

            List<DailyLog> userLogs = LogQueries.getLogs(c, user);  //get userlogs
            List<Goal> userGoals = GoalQueries.getGoals(c, user);   //get user Goals

            user.getGoals().clear(); user.getGoals().addAll(userGoals); //load user goals
            user.getLogs().clear(); user.getLogs().addAll(userLogs);    //load user logs

            for (Goal g : user.getGoals()) {
                List<DailyLog> goalLogs = LogQueries.getLogs(c, user, g);
                g.getLogs().clear(); g.getLogs().addAll(goalLogs);
                Collections.sort(g.getLogs());
            }
            Collections.sort(user.getGoals());
            Collections.sort(user.getLogs());
            return user;
        }
        catch (SQLException e) {
            System.err.println("Exception: " + e.getMessage());
            return null;        //return null if unsuccessful
        }
    }

    public static String addLogDb(Connection c, DailyLog log) {
        if (log == null) return "Invalid log.";

        try {
            LogQueries.insertLog(c, log);
            return null;            //return null on success
        } catch (SQLException e) {
            System.err.println("Exception: " + e.getMessage());
            return "Unexpected error has occurred. Please try again.";
        }
    }







//-----End of database utilites-----------------------------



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


