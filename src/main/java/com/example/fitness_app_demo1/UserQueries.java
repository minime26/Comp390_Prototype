package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
11/21       Mo          Created class


 */

import java.net.PasswordAuthentication;
import java.sql.*;
import java.time.LocalDate;

public class UserQueries {
    //Insert a user into db
    private static final String INSERT_USER = """
        INSERT INTO users (user_id, reg_date, gender, pass, first_name,
            last_name, age, height, start_weight, current_weight,
            sec_ans1, sec_ans2, sec_ans3)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

    //check if user exists
    private static String IS_USER = "SELECT user_id FROM users WHERE user_id = ? COLLATE NOCASE";

    //retrieve a user
    private static String GET_USER = "SELECT * FROM users WHERE user_id = ? COLLATE NOCASE";

    private  static String  UPDATE_USER = """
                UPDATE users
                SET gender = ?, pass = ?, first_name = ?, last_name = ?,
                    age = ?, height = ?, start_weight = ?, current_weight = ?
                Where user_id = ? COLLATE NOCASE
           """;

    private  static String  UPDATE_USER_WEIGHT = """
                UPDATE users
                SET current_weight = ?
                WHERE user_id = ? COLLATE NOCASE
           """;

    private static String VALIDATE_RECOVERY_ANSWERS = """
                    SELECT sec_ans1, sec_ans2, sec_ans3
                    FROM users
                    WHERE user_id = ? COLLATE NOCASE
            """;

    public static String UPDATE_PASSWORD = """
                UPDATE users
                SET pass = ?
                WHERE user_id = ? COLLATE NOCASE
            """;




    public static void insertUser(Connection c, String username, LocalDate regDate, String gender,
                                 String pass, String fname, String lname, int age, int height,
                                 double startWeight, String ans1, String ans2, String ans3) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(INSERT_USER)) {   //ps = template with ?
            //fill in ? with passed in values
            ps.setString(1, username.trim());
            ps.setString(2, regDate.toString());
            ps.setString(3, gender);
            ps.setString(4, pass);
            ps.setString(5, fname);
            ps.setString(6, lname);
            ps.setInt(7, age);
            ps.setInt(8, height);
            ps.setDouble(9, startWeight);
            ps.setDouble(10, startWeight);
            ps.setString(11, normalize(ans1));
            ps.setString(12, normalize(ans2));
            ps.setString(13, normalize(ans3));
            ps.executeUpdate();       //execute sql command

        }
    }

    public static void insertUser(Connection c, User user) throws SQLException {
        insertUser(
                c,
                user.getUserName(),
                user.getRegDate(),
                user.getGender().name(),
                user.getPassword(),
                user.getFName(),
                user.getLName(),
                user.getAge(),
                user.getHeight(),
                user.getStartWeight(),
                user.getSA1(),
                user.getSA2(),
                user.getSA3()
        );
    }


//---------------------
    //check if current user
    public static boolean isCurrentUser(Connection c, String username) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(IS_USER)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();       //return true if matching username exists
            }
        }
    }

    //get user
    public static User getUser(Connection c, String username) throws SQLException {
        if (username == null) return null;

        try (PreparedStatement ps = c.prepareStatement(GET_USER)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next())
                    return null;        //return null if user not found
                //else get user data
                String uname = rs.getString("user_id");
                LocalDate regDate = LocalDate.parse(rs.getString("reg_date"));
                User.Gender gender = User.Gender.valueOf(rs.getString("gender"));
                String pass = rs.getString("pass");
                String fname = rs.getString("first_name");
                String lname = rs.getString("last_name");
                int age = rs.getInt("age");
                int height = rs.getInt("height");
                double startWeight = rs.getDouble("start_weight");
                double currentWeight = rs.getDouble("current_weight");
                String a1 = rs.getString("sec_ans1");
                String a2 = rs.getString("sec_ans2");
                String a3 = rs.getString("sec_ans3");

                return new User(uname, pass, regDate, fname, lname,
                        age, gender, height, startWeight, currentWeight, 0,
                        a1, a2, a3);
            }
        }
    }

    //update user
    public static boolean updateUser(Connection c, User user) throws SQLException {
        if (user == null) return false;

        try (PreparedStatement ps = c.prepareStatement(UPDATE_USER)) {
            ps.setString(1, user.getGender().name());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFName());
            ps.setString(4, user.getLName());
            ps.setInt(5, user.getAge());
            ps.setInt(6, user.getHeight());
            ps.setDouble(7, user.getStartWeight());
            ps.setDouble(8, user.getCurrWeight());

            ps.setString(9, user.getUserName().trim());

            int match = ps.executeUpdate();
            return match != 0;
        }
    }

    public static boolean updatePassword(Connection c, String username, String password) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE_PASSWORD)) {
            ps.setString(1, password);
            ps.setString(2, username.trim());

            int match = ps.executeUpdate();
            return match != 0;
        }
    }

    //validate password
    public static boolean validatePass(Connection c, String username,
                                       String password) throws SQLException {

        if (username == null || password == null) return false;

        String sql = "SELECT pass FROM users WHERE user_id = ? COLLATE NOCASE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;

                String pass = rs.getString(1);  //get password
                return pass.equals(password);           //check if password match
            }
        }
    }

    //normalize string
    public static String normalize(String s) {
        return s.trim().toLowerCase();
    }

    public static void updateCurrentWeight(Connection c, User user, double current_weight) throws SQLException {
        String username = user.getUserName().trim();

        try (PreparedStatement ps = c.prepareStatement(UPDATE_USER_WEIGHT)) {
            ps.setDouble(1, current_weight);
            ps.setString(2, username);
            ps.executeUpdate();
        }
    }

    public static boolean validateRecoveryAns(Connection c, String username,
                                              String a1, String a2, String a3) throws SQLException{

        if (!isCurrentUser(c, username)) return false;

        try (PreparedStatement ps = c.prepareStatement(VALIDATE_RECOVERY_ANSWERS)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                String userAnswer1 = rs.getString("sec_ans1");
                String userAnswer2 = rs.getString("sec_ans2");
                String userAnswer3 = rs.getString("sec_ans3");

                return a1.equals(userAnswer1) && a2.equals(userAnswer2) &&
                        a3.equals(userAnswer3);

            }

        }

    }


}
