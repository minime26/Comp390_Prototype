package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
11/17       Mo          Created class


 */

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static java.lang.String.format;

public class Goal implements Comparable<Goal> {



    private final User user;
    private boolean isActive;
    private int goalId = 0;

    private final double startWeight;
    private final double targetWeight;
    private double currentWeight;       //acts as end weight if not active goal

    private LocalDate startDate;
    private LocalDate endDate;

    private List<DailyLog> logs = new ArrayList<>();        //logs associated with this goal

    public Goal (User user, double startWeight, double targetWeight, LocalDate startDate) {
        this.isActive = true;
        this.user = user;
        this.startWeight = startWeight;
        setCurrentWegight(startWeight);
        this.targetWeight = targetWeight;
        this.startDate = startDate;
    }
    //secondary constructor - creates log using user's current weight as startweight
    public Goal(User user, double targetWeight, LocalDate startDate) {
        this(user, user.getCurrWeight(), targetWeight, startDate);
    }

    //for database
    public Goal(User user, boolean isActive, double startWeight, double
                currentWeight, double targetWeight, LocalDate startDate, LocalDate endDate, int id) {

        this(user, startWeight, targetWeight, startDate);
        setActive(isActive);
        setCurrentWegight(currentWeight);
        setEndDate(endDate);
        setGoalId(id);
    }

//-----Getters------------------------------------------------------


    public double getCurrWeight() {
        return 0;
    }

    public User getUser() {
        return user;
    }

    public boolean isActive() {
        return isActive;
    }

    public double getStartWeight() {
        return startWeight;
    }

    public double getTargetWeight() {
        return targetWeight;
    }

    public double getCurrentWeight() {
        return currentWeight;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public List<DailyLog> getLogs() {
        return logs;
    }

    public int getGoalId() {return this.goalId;}

//Setters---------------------------------------

    public void setGoalId(int id) {this.goalId = id; }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void setCurrentWeight(double currentWeight) {
        this.currentWeight = currentWeight;
    }

    public void setCurrentWegight() {                   //sets user's current weight as current weight
        this.currentWeight = user.getCurrWeight();
    }

    public void setCurrentWegight(double w) {                   //sets user's current weight as current weight
        this.currentWeight = w;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public void setComplete() {     //set goal as complete
        this.isActive = false;      //make inactive
        if (logs.isEmpty())         //if no logs, end date = today
            this.endDate = LocalDate.now();
        else                        //else end date = last log date
            this.endDate = logs.getLast().getDate();
    }



//----Helper methods---------------------------------------
    public void addLog(DailyLog log) {
        if (log == null) return;
        logs.add(log);
        Collections.sort(logs); // Automatically sorts oldest to newest using compareTo
        this.currentWeight = logs.getLast().getWeight();
    }
    public boolean remove(DailyLog log) {
        return logs.remove(log);
    }

    public double getProgress() {
        return Calculator.calcProgress(this);
    }

    //CompareTo - Comparable<Goal> : sort by date
    @Override
    public int compareTo(Goal other) {
        if (this.startDate == null || other.startDate == null) {
            return 0;
        }
        return this.startDate.compareTo(other.startDate);
    }

    public String Summary() {
        int m = startDate.getMonthValue();
        int d = startDate.getDayOfMonth();
        int y = startDate.getYear();
        String start = String.format("%d/%d/%d", d, m, y);
        return format(
        "Current Weight(lbs):\t%.1f%n" +
        "Weight Goal(lbs):\t%.1f%n%n" +
        "Start Weight(lbs):\t%.1f%n%n" +
        "Current progress:\t%.1f%%%n%n" +
        "Started:\t%s%n" +
        "Time elapsed:\t%d  days",
                currentWeight, targetWeight,
                startWeight,
                getProgress(),
                start,
                Calculator.dateDiff(startDate, LocalDate.now()));
    }

    public String toString() {
        return format("Start Date: %s | Goal(lbs): %.1f | Progress: %.1f%% | Duration(days): %d",
                        startDate ,targetWeight, getProgress(),
                        Calculator.dateDiff(startDate, LocalDate.now()));
    }



}
