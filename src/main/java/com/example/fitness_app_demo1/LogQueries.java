package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
11/22       Mo          Created class
12/6        Mo          updated create log to ref column name instead of using index


 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LogQueries {

    private static String ADD_LOG = """
                INSERT INTO logs (user_id, log_date,
                    weight, steps, consumed, burned,
                    activity, duration, bmi, goal_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String GET_LOGS = """
                SELECT log_id, log_date, weight, steps, 
                       consumed, burned, activity, duration, bmi
                FROM logs
                WHERE user_id = ? COLLATE NOCASE
            """;

    private static final String GET_LOG_ID = """
                SELECT * FROM logs
                WHERE user_id = ? COLLATE NOCASE AND log_id = ?
            """;
    private static final String GET_LOG_DATE = """
                SELECT * FROM logs
                WHERE user_id = ? COLLATE NOCASE AND log_date = ?
            """;

    private static final String GET_LOGS_GOAL = """
                SELECT * FROM logs
                WHERE user_id = ? COLLATE NOCASE
                    AND goal_id = ?
            """;

    private static final String UPDATE_LOG = """
                UPDATE logs
                SET weight = ?, steps = ?, consumed = ?,
                     burned = ?, activity = ?,
                    duration = ?, bmi = ?
                WHERE user_id = ? COLLATE NOCASE AND log_date = ?
            """;

    private static final String REMOVE_LOG = """
            DELETE FROM logs
            WHERE log_id = ? AND user_id = ? COLLATE NOCASE
        """;

    private static final String REMOVE_LOG_DATE = """
            DELETE FROM logs
            WHERE log_date = ? AND user_id = ? COLLATE NOCASE
        """;

    private static final String REMOVE_LOGS = """
            DELETE FROM logs
            WHERE user_id = ? COLLATE NOCASE
        """;


    //add log
    public static void insertLog (Connection c, String username, LocalDate log_date,
                                  double weight, int steps, int consumed, int burned, DailyLog.Activity activity,
                                  Integer duration, double bmi, int goalId) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(ADD_LOG)) {
            ps.setString(1, username.trim());
            ps.setString(2, log_date.toString());
            ps.setDouble(3, weight);
            ps.setInt(4, steps);
            ps.setInt(5, consumed);
            ps.setInt(6, burned);
            ps.setString(7, (activity == null) ? null : activity.name());
            ps.setInt(8, (duration == null) ? -1 : duration);  //-1 - sentinel for null
            ps.setDouble(9, bmi);
            ps.setInt(10, goalId);

            ps.executeUpdate();     //execute insert
        }

    }

    public static void insertLog(Connection c, DailyLog log) throws SQLException {
        if (log ==null) return;


        insertLog(c, log.getUser().getUserName(),
                    log.getDate(), log.getWeight(),
                    log.getSteps(), log.getCalsConsumed(), log.getCalsBurned(),
                    log.getWorkout(), log.getWoDuration(), log.getBmi(),
                    log.getUser().getActiveGoal().getGoalId());
    }

    //get user logs
    public static List<DailyLog> getLogs(Connection c, User user) throws SQLException {
        List<DailyLog> userLogs = new ArrayList<>();
        if (user == null) return userLogs;                  //if user=null, return empty list

        try (PreparedStatement ps = c.prepareStatement(GET_LOGS)) {
            ps.setString(1, user.getUserName().trim());

            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    DailyLog log = createLog(rs, user);
                    userLogs.add(log);
                }
                return userLogs;
            }

        }
    }

    //get user logs for a specific goal
    public static List<DailyLog> getLogs(Connection c, User user, Goal goal) throws SQLException {
        List<DailyLog> goalLogs = new ArrayList<>();
        if (user == null || goal == null) return goalLogs;                  //if user=null, return empty list

        try (PreparedStatement ps = c.prepareStatement(GET_LOGS_GOAL)) {
            ps.setString(1, user.getUserName().trim());
            ps.setInt(2, goal.getGoalId());

            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    DailyLog log = createLog(rs, user);
                    goalLogs.add(log);
                }
                return goalLogs;
            }

        }
    }

    //get log by id
    public static DailyLog getLog(Connection c, User user, int id) throws SQLException {
        if (user == null) return null;      //return null if user=null

        try (PreparedStatement ps = c.prepareStatement(GET_LOG_ID)) {
            ps.setString(1, user.getUserName().trim());
            ps.setInt(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;        //null if log was not found
                return createLog(rs, user);
            }
        }
    }

    //get log by date
    public static DailyLog getLog(Connection c, User user, LocalDate date) throws SQLException {
        if (user == null || date == null) return null;      //return null if user=null

        try (PreparedStatement ps = c.prepareStatement(GET_LOG_DATE)) {
            ps.setString(1, user.getUserName().trim());
            ps.setString(2, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;        //null if log was not found
                return createLog(rs, user);
        }
    }
    }

    //update log
    private boolean updateLog(Connection c, DailyLog log) throws SQLException {
        if (log ==null) return false;

        try (PreparedStatement ps = c.prepareStatement(UPDATE_LOG)) {
            ps.setDouble(1, log.getWeight());
            ps.setInt(2, log.getSteps());
            ps.setInt(3, log.getCalsConsumed());
            ps.setInt(4, log.getCalsBurned());
            ps.setString(5, log.getWorkout() == null ? null : log.getWorkout().name());
            ps.setInt(6, log.getWoDuration() == null ? -1 : log.getWoDuration());
            ps.setDouble(7, log.getBmi());
            ps.setString(8, log.getUser().getUserName().trim());
            ps.setString(9, log.getDate().toString());

            return ps.executeUpdate() != 0;
        }
    }

    // Remove a log for a specific user
    public static boolean removeLog(Connection c, User user, int logId) throws SQLException {
        if (user == null) return false;

        try (PreparedStatement ps = c.prepareStatement(REMOVE_LOG)) {
            ps.setInt(1, logId);
            ps.setString(2, user.getUserName().trim());
            return ps.executeUpdate() > 0;
        }
    }

    // Remove a log for a specific user and date
    public static boolean removeLog(Connection c, User user, LocalDate date) throws SQLException {
        if (user == null) return false;

        try (PreparedStatement ps = c.prepareStatement(REMOVE_LOG_DATE)) {
            ps.setString(1, date.toString());
            ps.setString(2, user.getUserName().trim());
            return ps.executeUpdate() > 0;
        }
    }

    // Remove all logs for a user
    public static boolean clearLogs(Connection c, User user) throws SQLException {
        if (user == null) return false;

        try (PreparedStatement ps = c.prepareStatement(REMOVE_LOGS)) {
            ps.setString(1, user.getUserName().trim());
            return ps.executeUpdate() > 0;
        }
    }



//-------Helper methods---------------------------------

    //returns a log using user and rs
    private static DailyLog createLog(ResultSet rs, User user) throws SQLException {
        if (user== null) return null;        //null if no user was passed in

        int logId = rs.getInt("log_id");
        LocalDate date = LocalDate.parse(rs.getString("log_date"));
        double weight = rs.getDouble("weight");
        int steps = rs.getInt("steps");
        int consumed = rs.getInt("consumed");
        int burned = rs.getInt("burned");

        String activity = rs.getString("activity");
        DailyLog.Activity wo = activity == null ? null : DailyLog.Activity.valueOf(activity);

        int duration = rs.getInt("duration");
        Integer woDuration = duration == -1 ? null : duration;

        double bmi = rs.getDouble("bmi");

        if (wo == null) {
            DailyLog log = new DailyLog(user, logId, date, weight, steps, consumed,
                    burned, bmi);
            return log;
        }
        else {
            DailyLog log = new DailyLog(user, logId, date, weight, steps, consumed,
                    wo, woDuration, burned, bmi);
            return log;
        }
    }

    //check if log for user and date exists. return log or null
    public static DailyLog isCurrentLog(Connection c, DailyLog log) throws SQLException {
        if (log == null) return null;           //null if no log passed in or log not found
        String CHECK_LOG = "SELECT * FROM logs WHERE user_id = ? COLLATE NOCASE AND log_date = ?";

        try (PreparedStatement ps = c.prepareStatement(CHECK_LOG)) {
            ps.setString(1, log.getUser().getUserName().trim());
            ps.setString(2, log.getDate().toString());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return createLog(rs, log.getUser());
            }
        }
    }





}
