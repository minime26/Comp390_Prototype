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

public class Goal implements Comparable<Goal> {


    //ID for goal
    private final int goalID;
    private User user;
    private boolean isActive;

    private double startWeight;
    private double targetWeight;
    private double currentWeight;       //acts as end weight if not active goal

    private LocalDate startDate;
    private LocalDate endDate;

    private List<DailyLog> logs = new ArrayList<>();        //logs associated with this goal

    public Goal (User user, double startWeight, double targetWeight, LocalDate startDate) {
        this.goalID = Calculator.generateGoalId();
        this.isActive = true;
        this.user = user;
        this.startWeight = startWeight;
        this.targetWeight = targetWeight;
    }
    //secondary constructor - creates log using user's current weight as startweight
    public Goal(User user, double targetWeight, LocalDate startDate) {
        this(user, user.getCurrWeight(), targetWeight, startDate);
    }


    public double getCurrWeight() {
        return 0;
    }
    public int getGoalID() {
        return goalID;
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

//Setters---------------------------------------


    public void setActive(boolean active) {
        isActive = active;
    }

    public void setCurrentWeight(double currentWeight) {
        this.currentWeight = currentWeight;
    }

    public void setCurrentWegight() {                   //sets user's current weight as current weight
        this.currentWeight = user.getCurrWeight();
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

    /* toString
    "Current Weight: %.1f  |  Weight Goal: %.1f%n%n" +
                             "Current progress towards goal: %.1f%%",
                                targetWeight,
                             getProgress());
    }


     */

}
