package com.example.fitness_app_demo1;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/9        Mo          Created class, added attributes
10/10       Mo          Added core structure - getters/setters, helper methods
10/12       Mo          Added methods to get first/last log and progress dynamically
10/17       Mo          Added toString
10/25       Mo          Added password field and getters/setters for it
11/8        Mo          Added enum for gender
                        changed height type to int
11/17       Mo          Added goal list that holds all goals and methods to update active/inactive goal state



 */


public class User {
    //--------Attributes - immutable
    private final String userName;
    private final LocalDate regDate;

    //password recovery
    public static String q1 = "What is your favorite color?";
    public static String q2 = "What town were your born in?";
    public static String q3 = "What was the name of the street you grew up on?";

    private String a1, a2, a3;

    //Enum for Gender
    public enum Gender{
        MALE("Male"), FEMALE("Female"),
            PREFER_NOT_TO_ANSWER("Prefer not to answer");
        private final String gender;

        Gender(String g) { this.gender = g;}

        public String toString() {return gender; }
    }
    private Gender gender;                      //Male, female, prefer-not-to-answer

    //Attributes - mutable
    private String pass;
    private String fName;                       //First name
    private String lName;                       //Last name
    private int age;

    private int height;                      //inches

    private double startWeight;                 //Starting weight (lbs)
    private double currWeight;                  //Current weight

    List<DailyLog> logs = new ArrayList<>();        //List of daily entries
    List<Goal> goals = new ArrayList<>();           //List of goals - keep last as active


    //----------Primary Constructor - takes regDate
    public User(String userName, LocalDate regDate, String fName, String lName, int age,
                Gender gender, int height, double startWeight, double targetWeight,
                String ans1, String ans2, String ans3)
    {
        this.userName = userName; this.regDate = regDate;       //Assign immutable

        setA1(ans1); setA2(ans2); setA3(ans3);       //set security questions

        setFName(fName); setLName(lName);
        setAge(age); setGender(gender); setHeight(height);

        setStartWeight(startWeight);

        //create new goal using target weight if greater than 0
        if (targetWeight > 0) {
            Goal goal = new Goal(this, targetWeight, regDate);
            goals.add(goal);        //add to list
        }

    }
    //----------Secondary Constructor - sets regDate to the current day
    public User(String userName, String fName, String lName, int age,
                Gender gender, int height, double startWeight, double targetWeight,
                String ans1, String ans2, String ans3)
    {
        this(userName, LocalDate.now() , fName, lName, age, gender,height ,startWeight , targetWeight
                , ans1, ans2, ans3);
    }

    //----------THird Constructor - accepts password
    public User(String userName, String password, String fName, String lName, int age,
                Gender gender, int height, double startWeight, double targetWeight,
                String ans1, String ans2, String ans3)
    {
        this(userName, LocalDate.now() , fName, lName, age, gender,height ,startWeight , targetWeight
                , ans1, ans2, ans3);
        setPassword(password);
    }

    //----------load user from db
    public User(String userName, String password, LocalDate regDate, String fName, String lName, int age,
                Gender gender, int height, double startWeight, double currentWeight, double targetWeight,
                String ans1, String ans2, String ans3)
    {
        this(userName, regDate , fName, lName, age, gender,height ,startWeight , targetWeight, ans1, ans2, ans3);
        setPassword(password);
        setCurrWeight(currentWeight);
    }

    //security answers
    public String getSA1() {return this.a1;}
    public String getSA2() {return this.a2;}
    public String getSA3() {return this.a3;}
//---------------------------Setters-----------------------------------------------------------------------------------------------------------------------------------------------------------

    public void setPassword(String p) {
        if (p == null || p.isBlank())
            throw new IllegalArgumentException("Password cannot be null or blank.");
        this.pass = p;

    }
    public void setGender(Gender gender) {        //Gender name
        if(gender == null)
            throw new IllegalArgumentException("Invalid gender option.");                       //Throw exception if selection is out of scope.
        this.gender = gender;
    }

    public void setLName(String lName) {        //Last name
        if(lName == null || !lName.matches("[a-zA-Z\\-]+"))                                       //Only accept letters and -
            throw new IllegalArgumentException("Invalid last name entry.");
        this.lName = lName;
    }

    public void setFName(String fName) {        //Last name
        if(fName == null || !fName.matches("[a-zA-Z\\-]+"))
            throw new IllegalArgumentException("Invalid first name entry.");
        this.fName = fName;
    }

    public void setAge(int age) {
        if (age < 12)
            throw new IllegalArgumentException("Must be at least 12 years old.");
        this.age = age;
    }

    public void setHeight(int inches) {
        if(inches<36)                           //Implicit floor for height is 3ft
            throw new IllegalArgumentException("Invalid height entry.");
        this.height = inches;
    }

    public void setStartWeight(double lbs) {
        if(lbs <= 0)                            //Check for 0 or negative entries
            throw new IllegalArgumentException("Weight must be positive.");
        this.startWeight = lbs;
        this.currWeight = lbs;
    }


    public void setCurrWeight(double lbs) {
        if(lbs <= 0)                            //Check for 0 or negative entries
            throw new IllegalArgumentException("Weight must be positive.");
        this.currWeight = lbs;
    }

    public void setNewGoal(double targetWeight) {
        Goal active = getActiveGoal();
        if (active != null)
            active.setComplete();      //complete last goal
        Goal goal = new Goal(this, targetWeight, LocalDate.now());
        goals.add(goal);        //add to list
        Collections.sort(goals);    //keep goals sorted by date
    }

    public void setNewGoal(Goal goal) {
        Goal active = getActiveGoal();
        if (active != null)
            active.setComplete();      //complete last goal
        goals.add(goal);        //add to list
        Collections.sort(goals);    //keep goals sorted by date
    }

    public void setA1(String a) { this.a1 = a.trim().toLowerCase();}
    public void setA2(String a) { this.a2 = a.trim().toLowerCase();}
    public void setA3(String a) { this.a3 = a.trim().toLowerCase();}

//---------------------------Getters-----------------------------------------------------------------------------------------------------------------------------------------------------------

    public String getUserName() {return this.userName; }
    public String getPassword() {return this.pass; }
    public LocalDate getRegDate() {return this.regDate; };

    public String getFName() {return this.fName; }
    public String getLName() {return this.lName; }

    public Gender getGender() {return this.gender; }

    public int getAge() {return this.age; }
    public int getHeight() {return this.height; }
    public double getCurrWeight() {return this.currWeight; }

    public double getStartWeight() {return this.startWeight; }

    public Goal getActiveGoal() {
        if (goals.isEmpty()) {
            return null;
        }
        Goal latest = goals.getLast();
        return latest.isActive() ? latest : null;
    }

    public List<DailyLog> getLogs() {return this.logs; }        //Return a collection of the logs

    public List<Goal> getGoals() {return this.goals; }

    public List<DailyLog> getLogs(LocalDate date) {            //Return a collections of logs from given date
        List<DailyLog> targetLogs = new ArrayList<>();
        if (this.logs == null || this.logs.isEmpty())           //Check for null/empty
            return targetLogs;

        for (DailyLog log : this.logs) {                        //Add and return all logs for the given date
            if (log.getDate().equals(date))
                targetLogs.add(log);
        }
        return targetLogs;
    }

    public double getCurBMI() {                    //Return BMI using current weight
        return Calculator.calcBmi(this.currWeight, this.height);
    }

    public DailyLog getOldestLog() {
        if (logs.isEmpty()) return null;
        return logs.getFirst();
    }
    public DailyLog getLatestLog() {
        if (logs.isEmpty()) return null;
        return logs.getLast();
    }

    public String getA1() {return this.a1; }
    public String getA2() {return this.a2; }
    public String getA3() {return this.a3; }


//-------------------------Helper methods-------------------------------------------------------------------------------------------------------------------------------------------------------

    public void addLog(DailyLog log) {
        if(log == null)
            throw new IllegalArgumentException("Log cannot be null.");
        if (!this.equals(log.getUser())) {
            throw new IllegalArgumentException("The log does not belong in this profile.");
        }
        removeLog(log.getDate());
        this.logs.add(log);                             //Append the log list
        Collections.sort(this.logs);                    //sort by date
        if (!this.logs.isEmpty())
            setCurrWeight(logs.getLast().getWeight());      //Update current_weight the most recent log
        Goal activegoal = getActiveGoal();
        if (activegoal != null)
            getActiveGoal().addLog(log);
    }

    public void removeAllLogs() { this.logs.clear(); }      //Clear logs

    public boolean removeLog(DailyLog log) {
        if (log ==null || logs.isEmpty()) return false;
        getActiveGoal().remove(log);    //remove from active goal
        return logs.remove(log);        //returns a boolean

    }

    public boolean removeLog(LocalDate date) {              //Remove log for a specific date
        if (date == null) return false;                     //Null check
        boolean removed = false;

        Iterator<DailyLog> it = logs.iterator();            //Iterate through logs
        while (it.hasNext()) {
            DailyLog l = it.next();
            if (l.getDate().equals(date)) {                 //If log exists for given date - remove log(s)
                getActiveGoal().remove(l);                  //remove from active goal
                it.remove();
                removed = true;
            }
        }
        return removed;                                     //Return false if no log found for the date.
    }


    //Override equals method to compare 2 users
    public boolean equals(Object o) {
        if (this == o) return true;     //Check for reference
        if (!(o instanceof User)) return false;
        return this.userName.trim().equalsIgnoreCase(((User) o).getUserName().trim());  //Check usernames
    }

    //toString method
    public String toString() {          //String representation of a user
        String date = regDate.format(DateTimeFormatter.ofPattern("dd/MM/yy"));
        int ft = (int)height/12;
        int in = (int)height%12;

        return String.format(
                             "Created: %s%n" +
                             "Username: %s%n%n" +
                            "Name: %s %s%n" +
                             "Age: %d%n" +
                             "Gender: %s%n" +
                             "Height: %d'%d%n%n" +
                             "Start Weight: %.1f%n" +
                             "Current Weight: %.1f",

                                getRegDate(),
                                getUserName(),
                             fName, lName, age,
                             gender, ft, in,
                             startWeight,
                             currWeight);
    }


}
