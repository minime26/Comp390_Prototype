package com.example.fitness_app_demo1;

/*
Changes:
Date        Name        Edits
====        =====       ==============================================
10/8        Mo          Created a simple demo to confirm javafx libraries are functional.
10/17       Mo          Adjusted to work with fitness app demo.
10/19       Mo          Adjusted to instantiate the main controller and pass the main stage
10/25       Mo          Added UserManager object to pass to Controller
11/16       Mo          Completed setting up registration and loginView button handlers
                        Added validation on submit button click in registration page

*/




import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.layout.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;


public class Main extends Application {



    @Override
    public void start(Stage stage) throws IOException, SQLException {
        stage.setTitle("Fitness Tracker");

        //create new database and init
        Database db = Database.production();
        try {
            DbInit.init(db);
        }
        catch (SQLException e) {
            System.err.println("Database initialization unsuccessful: " + e.getMessage());
            return; //Exit without opening UI
        }
        //Create new UserManager object and pass to Controller
        UserManager manager = new UserManager(db);
        Controller mainController = new Controller(stage, manager);       //Create new app object, passing in the stage

        stage.show();


    }


    public static void main(String[] args) {
        launch(args);

        /* Used for test
        try {
            Database db = Database.testDb();
            try(Connection c = db.getConnection()) {
                DbInit.init(c);
                Calculator.print("Connection Successful");
                UserQueries.insertUser(c, "username", LocalDate.now(), User.Gender.MALE.name(),
                        "pass", "First", "Last", 20, 68, 140);
                Calculator.print("insertUser Successful");
                System.out.printf("%s %b%n","Current user? -> ",
                        UserQueries.isCurrentUser(c,"username"));
                System.out.printf("%s %b%n","Current user? -> ",
                        UserQueries.isCurrentUser(c,"Username"));
                System.out.printf("%s %b%n","Current user? -> ",
                        UserQueries.isCurrentUser(c,"username1"));
            }

        } catch (SQLException e) {
            System.err.println("Unsuccessful: " + e.getMessage());
        }

         */

    }



}
