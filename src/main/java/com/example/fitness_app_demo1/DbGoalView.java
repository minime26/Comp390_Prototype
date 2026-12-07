package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
12/4       Mo          created/completed class - separated from DashboardView


 */

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DbGoalView {

    //root node - vert splitpane {active goal | all goals / progressbar
    private SplitPane vert = new SplitPane();
    private SplitPane goalSplitPane = new SplitPane();      // top pane of vert {current goal | all goals}

    private ListView<Goal> goalList;
    private Label maingoal;     //label for current goal

    //add goal
    private TextField targetWeight;
    private Button addGoal;

    //lower vert pane
    Label title = new Label();
    StackPane progressBox = new StackPane();        //holds progress bar

    public DbGoalView() {
        goalView();
        goalSplitPane.setDividerPositions(0.4);

        vert.setDividerPositions(0.8);  //vertical pane {50/50}
        vert.setOrientation(Orientation.VERTICAL);

    }

//-----------_Getters-----------------------------
    public SplitPane getRootNode() { return this.vert; }
    public SplitPane getGoalSplitPane() { return this.goalSplitPane; }
    public Label getProgressBarTitle() {return this.title; }

    //nodes that hold goal info
    public Label getMaingoal() { return this.maingoal; }
    public ListView<Goal> getListView() { return this.goalList; }

    //add goal
    public TextField getTargetWeight() {return this.targetWeight; }
    public Button getAddGoal() { return this.addGoal; }

    public StackPane getProgressBox() {return this.progressBox;}


    public void goalView() {
        title.setStyle("-fx-font-style: italic; -fx-font-weight: bold;"+
                "-fx-font-size: 18");

        //left-top
        VBox goalLeftBox = new VBox(10);
        goalLeftBox.setPadding(new Insets(0, 0, 5, 0));
        goalLeftBox.setAlignment(Pos.TOP_LEFT);

        // header
        Label goalHeader = new Label("Active Goal");
        goalHeader.setStyle("-fx-font-size: 16;" + "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-underline: false;" +
                "-fx-font-weight: bold;" + "-fx-border-color: #cfc4c4;" + "-fx-background-color: transparent;" +
                "-fx-border-radius: 15;" + "-fx-background-radius: 15;" + "-fx-padding: 5;");

        HBox logLeftSplitTop = new HBox(10);
        logLeftSplitTop.setMaxWidth(Double.MAX_VALUE);
        logLeftSplitTop.getChildren().add(goalHeader);           //Add top label to hbox
        logLeftSplitTop.setStyle("-fx-padding: 0 0 5 0;" +
                "-fx-background-color: #c3b7b7;" + "-fx-alignment: center");

        maingoal = new Label();        //Active goal will be loaded into this label
        maingoal.setStyle("-fx-font-size: 18;" + "-fx-font-family: 'Segoe UI', 'Arial';" +
                "-fx-font-weight: normal;");
        maingoal.setAlignment(Pos.CENTER);

        goalLeftBox.getChildren().addAll(logLeftSplitTop, maingoal);  //add to left box of goal view


        //Vbox in splipane to hold logs - rightbar
        VBox rightBox = new VBox(10);
        rightBox.setPadding(new Insets(0,0, 5, 0));
        rightBox.setAlignment(Pos.TOP_LEFT);


        Label goalTitle = new Label("All Goals...");     //title for rightbox
        goalTitle.setStyle("-fx-font-size: 16;" + "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-underline: false;" +
                "-fx-font-weight: bold;" + "-fx-border-color: #cfc4c4;" + "-fx-background-color: transparent;" +
                "-fx-border-radius: 15;" + "-fx-background-radius: 15;" + "-fx-padding: 5;");
        HBox rightSplitTop = new HBox();

        rightSplitTop.setStyle("-fx-padding: 0 0 1 0;" + "-fx-background-color: #c3b7b7;" + "-fx-alignment: center");
        rightSplitTop.getChildren().add(goalTitle);           //Add goal title to hbox

        //add goal option---------------
        HBox addLogView = new HBox(5);

        targetWeight = Elements.createTextField("Weight Goal (lbs)", 9);
        targetWeight.setTextFormatter(new TextFormatter<>(c -> {
            //reject any non-number inputs
            String text = c.getControlNewText();        //read input
            if (text.matches("[\\d]{0,3}")) {
                Elements.clearErStyle(targetWeight);
                return c;   //return a value that is guaranteed to parseDouble
            } else {
                Elements.applyErStyle(targetWeight);        //apply error styling if invalid input
                return null;
            }

        }));

        Region spacer = new Region();       //spacer to separate add goal button
        HBox.setHgrow(spacer, Priority.ALWAYS);

        addGoal = Elements.createButton("Add Goal");  //create add log button
        addGoal.setStyle("-fx-padding: 3 5 3 5");
        //add all to HBox
        addLogView.getChildren().addAll(targetWeight,spacer, addGoal);

        //add listview to hold goals-------------------
        goalList = new ListView<>();
        goalList.setStyle("-fx-font-size: 14;" + "-fx-font-family: 'Segoe UI', 'Arial';" +
                "-fx-font-weight: normal;");

        rightBox.getChildren().addAll(rightSplitTop, addLogView, goalList);
        goalList.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(goalList, Priority.ALWAYS);       //Fill vertically
        //add all to right and left to top-splitpane
        goalSplitPane.getItems().addAll(goalLeftBox, rightBox);
        goalSplitPane.setStyle("-fx-background-color: #f1eeee;");

        //add top splitpane and stackpane to vert
        vert.getItems().addAll(goalSplitPane, progressBox);
    }

    public void clearAddGoal() {
        this.targetWeight.clear();
    }




}
