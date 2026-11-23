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
    private static String INSERT_USER = """
            INSERT INTO users (user_id, reg_date, gender, pass, first_name,
                last_name, age, height, start_weight, current_weight)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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


    public static void insertUser(Connection c, String username, LocalDate regDate, String gender,
                                 String pass, String fname, String lname, int age, int height,
                                 double startWeight) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(INSERT_USER)) {   //ps = template with ?
            //fill in ? with passed in values
            ps.setString(1, username);
            ps.setString(2, regDate.toString());
            ps.setString(3, gender);
            ps.setString(4, pass);
            ps.setString(5, fname);
            ps.setString(6, lname);
            ps.setInt(7, age);
            ps.setInt(8, height);
            ps.setDouble(9, startWeight);
            ps.setDouble(10, startWeight);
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
                user.getStartWeight()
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
                String uname = rs.getString(1);
                LocalDate regDate = LocalDate.parse(rs.getString(2));
                User.Gender gender = User.Gender.valueOf(rs.getString(3));
                String pass = rs.getString(4);
                String fname = rs.getString(5);
                String lname = rs.getString(6);
                int age = rs.getInt(7);
                int height = rs.getInt(8);
                double startWeight = rs.getDouble(9);
                double currentWeight = rs.getDouble(10);

                //create and return user
                return new User(uname, pass, regDate, fname, lname,
                                age, gender, height, startWeight, currentWeight, 0);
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


}
