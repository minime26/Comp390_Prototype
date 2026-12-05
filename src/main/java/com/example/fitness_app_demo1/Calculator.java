package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/11       Mo          Created class.
                        Added calsBurned overloaded methods and delegation method using log instance.
10/12       Mo          Added method to calculate current progress.
10/25       Mo          Added instance static method and utility to generate unique log IDs

 */


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public final class Calculator {

    private static int logId = 1;
    private static int goalId = 1;
    //regex to match
    public static final String posIntRx = "^[1-9]\\d*$";
    public static final String posDoubleRgx = "^[1-9]\\d*(?:\\.\\d+)?$";

    private Calculator() {
    }             //Avoid instantiation, Calculator object not needed

    //-------------------Utilites--------------calc = shortened calculate----------------------------

    //Return the current unique ID to an added DailyLog and increment for the next cycle
    public static int generateLogId() {
        return logId++;
    }

    public static int generateGoalId() {
        return goalId++;
    }

    //BMI = (lbs*703) / inches(height)^2
    public static double calcBmi(double weight, double height) {
        if (height < 1) throw new IllegalArgumentException("Invalid height.");
        return (weight * 703) / Math.pow(height, 2);
    }

    //----Calories burned from just steps and no workout -- Weight-adjusted
    public static int calcCalsBurned(int steps, double weight) {       //cals = steps * (lbs * 0.00025)
        return (int) (steps * (weight * 0.00025));
    }

    //Overloaded calsBurned using steps and activity
    public static int calcCalsBurned(DailyLog.Activity activity, int duration,
                                     int steps, double weight) {
        //Steps = MET * weight (kg) * duration (hours)
        double met = getMet(activity);
        int woSteps = estSteps(activity, duration);
        double weight_kg = weight / 2.20462;        //Convert lbs to kg
        double duration_hr = duration / 60.0;         //Convert mins to hrs

        int calsFromWo = (int) (met * weight_kg * duration_hr);      //Burned from activity

        int remainingSteps = Math.max(0, steps - woSteps);        //Get remaining steps
        int calsFromSteps = calcCalsBurned(remainingSteps, weight); //Burned from steps

        return calsFromSteps + calsFromWo;              //Return total burned.

    }

    //Calculate user progress --------- //((start_weight - log_weight)/start_weight - goal) * 100
    public static double calcProgress(Goal goal) {
        if (goal.getCurrWeight() == goal.getTargetWeight()
                || goal.getStartWeight() == goal.getTargetWeight())
            return 100.0;       //Check if goal has been reached

        double curDif = goal.getStartWeight() - goal.getCurrentWeight();
        double origDif = goal.getStartWeight() - goal.getTargetWeight();

        double progress = (curDif / origDif) * 100;

        return Math.max(0.0, Math.min(100, progress));        //clamp progress

    }


//-------------------Helper Methods-----------------------------------------------------------------------------


    //Estimate MET based on activity
    public static double getMet(DailyLog.Activity activity) {
        double met = 0;
        switch (activity) {
            case CARDIO:
                met = 8.0;
                break;
            case CYCLING:
                met = 6.0;
                break;
            case WEIGHTS:
                met = 3.5;
                break;
        }
        return met;
    }

    //Estimate steps based on activity
    public static int estSteps(DailyLog.Activity activity, int duration) {
        int rate = 0;            //steps/min
        switch (activity) {
            case CARDIO:
                rate = 130;
                break;
            case WEIGHTS:
                rate = 25;
                break;
        }   //CYCLING = 0

        return rate * duration;         //rate * mins = estimated_steps
    }

    //Method to decide which calcCalsBurned to use - given log data
    public static int calcCalsBurned(DailyLog log) {
        if (log.getWoDuration() != null && log.getWoDuration() > 0) {
            //cals burned = steps + workout
            return calcCalsBurned(log.getWorkout(), log.getWoDuration(), log.getSteps(), log.getWeight());
        }
        //cals burned from steps only
        return calcCalsBurned(log.getSteps(), log.getWeight());
    }

    //-----Return localdate using ints or strings
    public static LocalDate toLocalDate(int mo, int dd, int yyyy) {
        LocalDate date = LocalDate.of(yyyy, mo, dd);
        return date;
    }

    public static LocalDate toLocalDate(String mo, String dd, String yyyy) {
        int m = Integer.parseInt(mo.trim());
        int d = Integer.parseInt(dd.trim());
        int y = Integer.parseInt(yyyy.trim());
        String sDate = String.format("%02d/%02d/%04d", m, d, y);
        return toLocalDate(m, d, y);

    }

    //Return difference between 2 LocalDate
    public static int dateDiff(LocalDate start, LocalDate end) {
        if (start == null || end == null)
            throw new IllegalArgumentException("Dates cannot be null.");

        int diff = (int) ChronoUnit.DAYS.between(start, end);    //get # of days between data end - date start
        return diff;
    }

    //Convert to int / double
    public static int parseInt(String str) {
        if (str == null || str.isBlank())
            throw new IllegalArgumentException("Invalid number entered.");
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number entered.");
        }
    }

    public static double parseDouble(String str) {
        if (str == null || str.isBlank()) {
            throw new IllegalArgumentException("Invalid number entered.");
        }
        try {
            double value = Double.parseDouble(str.trim());
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Invalid number entered.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number entered.");
        }
    }

    public static void print(String s) {
        if (s.isBlank() || s == null)
            System.out.println("Nothing to see here...");
        else
            System.out.println(s);
    }


    //------------Graphing utilities----------------------


    public static List<DataPoint<Integer, Double>> getWeightPoints(User user) {
        List<DataPoint<Integer, Double>> points = new ArrayList<>();
        points.add(new DataPoint(1, user.getStartWeight()));     //starting weights as first point (day 1, startWeight)

        if (user.getLogs().isEmpty())        //If no logs for user, return first point
            return points;

        for (DailyLog i : user.getLogs()) {
            int x = dateDiff(user.getRegDate(), i.getDate()) + 1;   //day of log relative to registration date
            double y = i.getWeight();                           //Weight on that date
            points.add(new DataPoint(x, y));                    //Add to points
        }

        return points;

    }

    public static List<DataPoint<String, Double>> getBarChartPoints(User user) {
        List<DataPoint<String, Double>> points = new ArrayList<>();

        if (user.getGoals().isEmpty()) return points;

        for (Goal g : user.getGoals()) {
            String start = g.getStartDate().format(Elements.formatter);
            Double progress = g.getProgress();
            points.add(new DataPoint<>(start, progress));
        }
        return points;
    }

    public static double getProgressBarP(Goal goal) {
        double p = goal.getProgress() / 100;
        return Math.max(0, Math.min(100,p));
    }


}
