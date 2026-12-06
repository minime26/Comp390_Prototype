package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
11/22       Mo          Created class
12/4        Mo          updated constructor to connect with db properly
12/6        Mo          updated create goal to ref column name instead of using index


 */

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GoalQueries {




    private static final String GET_GOALS = """
                SELECT is_active, start_weight,
                    current_weight, target_weight,
                    start_date, end_date, goal_id
                    From goals
                WHERE user_id = ? COLLATE NOCASE
            """;

    private static final String DEACTIVATE_GOALS = """
            UPDATE goals
            SET is_active = 0, end_date = ?
            WHERE user_id = ? COLLATE NOCASE AND is_active = 1
        """;

    private static final String INSERT_GOAL = """
            INSERT INTO goals ( 
                user_id, is_active, start_weight, current_weight,
                target_weight, start_date, end_date )
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

    private static final String UPDATE_GOAL = """
                UPDATE goals
                SET is_active = ?, start_weight = ?, current_weight = ?,
                     target_weight = ?, start_date = ?, end_date = ?
                WHERE user_id = ? COLLATE NOCASE AND goal_id = ?
            """;


    //insert - if its active, deactive all other goals
    public static boolean insertGoal(Connection c, Goal goal) throws SQLException {
        if (goal == null || goal.getUser() == null || goal.getStartDate() == null) {
            return false;
        }

        String userName = goal.getUser().getUserName().trim();

        if (goal.isActive()) {      //if new goal and is active, deactivate all other goals
            try (PreparedStatement deactivate = c.prepareStatement(DEACTIVATE_GOALS)) {
                deactivate.setString(1, LocalDate.now().toString());
                deactivate.setString(2, userName);

                deactivate.executeUpdate();
            }
        }
        //get generated key RETURN_GENERATED_KEYS -> ps.getGeneratedKeys()
        try (PreparedStatement ps = c.prepareStatement(INSERT_GOAL, Statement.RETURN_GENERATED_KEYS)) {  //insert new goal
            ps.setString(1, userName);
            ps.setInt(2, goal.isActive() ? 1 : 0);
            ps.setDouble(3, goal.getStartWeight());
            ps.setDouble(4, goal.getCurrentWeight());
            ps.setDouble(5, goal.getTargetWeight());
            ps.setString(6, goal.getStartDate().toString());

            String date = goal.getEndDate() == null ? null : goal.getEndDate().toString();
            ps.setString(7, date);

            if (ps.executeUpdate() == 0) return false;

            try (ResultSet key = ps.getGeneratedKeys()) {   //set id for goal
                if (key.next()) goal.setGoalId(key.getInt(1));
            }
        }
        return true;
    }


    public static List<Goal> getGoals(Connection c, User user) throws SQLException {
        List<Goal> goals = new ArrayList<>();
        if (user == null) return goals;

        try (PreparedStatement ps = c.prepareStatement(GET_GOALS)) {
            ps.setString(1, user.getUserName().trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    goals.add(createGoal(rs, user));
                }
            }
        }
        return goals;
    }

    //update goal
    public static boolean updateGoal(Connection c, Goal goal) throws SQLException {
        if (goal == null) return false;

        try (PreparedStatement ps = c.prepareStatement(UPDATE_GOAL)) {
            int active = goal.isActive() ? 1 : 0;
            ps.setInt(1, active);
            ps.setDouble(2, goal.getStartWeight());
            ps.setDouble(3, goal.getCurrentWeight());
            ps.setDouble(4, goal.getTargetWeight());
            ps.setString(5, goal.getStartDate().toString());

            String date = goal.getEndDate() == null ? null : goal.getEndDate().toString();
            ps.setString(6, date);

            ps.setString(7, goal.getUser().getUserName().trim());
            ps.setInt(8, goal.getGoalId());

            return ps.executeUpdate() != 0;
        }
    }




//-------Helper methods---------------------------------

    //returns a Goal using rs and user
    private static Goal createGoal(ResultSet rs, User user) throws SQLException {
        if (user == null) return null;        //null if no user was passed in

        int active = rs.getInt("is_active");
        boolean isActive = active == 1;

        double startWeight = rs.getDouble("start_weight");
        double current = rs.getDouble("current_weight");
        double target = rs.getDouble("target_weight");
        LocalDate start = LocalDate.parse(rs.getString("start_date"));
        LocalDate end = isActive ? null : LocalDate.parse(rs.getString("end_date"));
        int id = rs.getInt("goal_id");

        return new Goal(user, isActive, startWeight, current, target, start, end, id);
    }



}
