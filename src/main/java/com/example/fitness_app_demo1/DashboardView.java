package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/21       Mo          Created class
10/24       Mo          Added basic UI additions to show User data/logs
10/25       Mo          Cosmetic adjustments to UI
10/30       Mo          Add line graph to the bottom of the dashboard
10/31       Mo          Add fields to create a new log


 */

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class DashboardView {

    Controller c;

    //Root node
    BorderPane root = new BorderPane();

    //Top bar
    Label usernameTl;
    ComboBox<String> views;
    Button logoutB;
    SplitPane vert = new SplitPane();                   //(Profile | logs) / Visual data




//===Profile view
    //LeftBox - profile info
    Label profile;    //Hold profile info
    SplitPane splitPane = new SplitPane();            //Profile | logs
    StackPane profileLowBox;


//    Label temp;                   Used for testing

//===log view
//RightBox - logs
    SplitPane logSplitPane = new SplitPane();
    ListView<DailyLog> list;            //Listview to view logs
    Label mainlog;
    //add log
    DatePicker datePicker;
    TextField weight;
    TextField steps;
    TextField calIntake;
    //workout (optional)
    ComboBox<DailyLog.Activity> activity;
    TextField dur;
    Button addLog;      //add log button
    //Lower - vert splitpane
    StackPane lowBox;

//----------------Constructor-------------------------------------------------
    public DashboardView(Controller c) {
        splitPane.setDividerPositions(1.0);         // 40/60 split
        vert.setDividerPositions(0.5);
        root.setCenter(vert);                 //Set vertical splitpane as center of the borderpane
        //Will be used to change different views
        vert.setOrientation(Orientation.VERTICAL);      //Set orientation - verticle
        buildTopBar();          //Create top and center panes on UI
        buildCenterPane();
    }

//---------------Getters--------------------------------
    public BorderPane getRootNode() { return this.root; }
    public SplitPane getSplitPane() { return this.splitPane; }
    //top bar
    public Label getUsernameTl() { return this.usernameTl; }
    public Button getLogoutTb() { return this.logoutB; }

    //left bar of splitpane
    public Label getProfileLl() { return this.profile; }

    //Right box of splitpane
    public ListView<DailyLog> getListView() { return this.list;}
        //add log elements
    public DatePicker getLogDatePicker() {return this.datePicker; }
    public TextField getLogWeight() {return this.weight; }
    public TextField getLogSteps() {return this.steps; }
    public TextField getLogCals() {return this.calIntake; }
    public ComboBox<DailyLog.Activity> getLogActivity() {return this.activity; }
    public TextField getLogDuration() {return this.dur; }
    public Button getAddLog() {return this.addLog; }

    //Lower - ver splitpane
    public StackPane getLowBox() {return lowBox; }


    //Create topbar - Profile: "username"       Logout
    public void buildTopBar() {


        HBox tbar = new HBox(10);
        tbar.setPrefHeight(40);
        tbar.setAlignment(Pos.CENTER_LEFT);
        tbar.setStyle("-fx-border-color: #433c3c;" + "-fx-border-width: 0 0 2 0;");     //Separate bottom border

        Region spacer = new Region();                       //Spacer to keep logout on the opposite end
        HBox.setHgrow(spacer, Priority.ALWAYS);             //Consume leftover space in the middle
        //Set label = username
        usernameTl = new Label();                           //Profile: "username"
        usernameTl.setFont(Font.font("System",FontWeight.SEMI_BOLD, FontPosture.ITALIC, 20));
        //Logout button
        logoutB = new Button("Logout");
        logoutB.setStyle("-fx-border-color: #746f6f;" + "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;");          //Rounded corners

        //view option
        views.setPromptText("View");
        views.getItems().setAll("Profile", "Logs", "Goals");


        tbar.getChildren().addAll(views, usernameTl,spacer,logoutB);       //Add elements to top bar
        root.setTop(tbar);          //Set top bar on the top of borderpane
    }

    //Create center splitpane - profile | logs
    public void buildCenterPane() {
        //Vbox in splitpane to hold Profile info - leftbox
        VBox leftBox = new VBox(10);
        leftBox.setPadding(new Insets(0,0,5,0));
        leftBox.setAlignment(Pos.TOP_LEFT);

        //Account header
        Label lprofile = new Label("Account");
        lprofile.setStyle("-fx-font-size: 16;" + "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-underline: false;" +
                        "-fx-font-weight: bold;" + "-fx-border-color: #cfc4c4;" + "-fx-background-color: transparent;" +
                        "-fx-border-radius: 15;" + "-fx-background-radius: 15;" + "-fx-padding: 5;");

        HBox leftSplitTop = new HBox(10);
        leftSplitTop.setMaxWidth(Double.MAX_VALUE);
        leftSplitTop.getChildren().add(lprofile);           //Add account label to hbox
        leftSplitTop.setStyle("-fx-padding: 0 0 5 0;" + "-fx-background-color: #c3b7b7;" + "-fx-alignment: center");
        leftSplitTop.setMaxWidth(Double.MAX_VALUE);

        profile = new Label();        //User info will be loaded into this label
        profile.setStyle("-fx-font-size: 18;" + "-fx-font-family: 'Segoe UI', 'Arial';" +
                "-fx-font-weight: normal;");
        profile.setAlignment(Pos.CENTER);

        leftBox.getChildren().addAll(leftSplitTop, profile);       //Add the hbox and profile to the leftbox

        //will be used for account changes, e.g., password changes
        VBox profileRightBox = new VBox(10);


        splitPane.getItems().addAll(leftBox, profileRightBox);       //Add left and right box to splitpane
        splitPane.setStyle("-fx-background-color: #f1eeee;");

        //Vertical split pane to placer user|log / visual data----------------


        //Hbox in the lower part of the vertical splitpane
        profileLowBox = new StackPane();
        Label placeHolder = new Label("Reserved for BarChart");
        placeHolder.setStyle("-fx-alignment: center; -fx-font-size: 30;");

        vert.getItems().addAll(splitPane, profileLowBox);  //Add top splitpane and bottom pane to stackpane


    }






}
