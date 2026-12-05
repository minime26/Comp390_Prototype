package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
12/1        Mo          Created class
12/4        Mo          Completed class - separated from DashboardView


 */
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

public class DbLogView {

    //===log view
    //rootpane
    SplitPane vert = new SplitPane();       //cert splitpane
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

    public DbLogView() {
        LogView();      //Render log view
        logSplitPane.setDividerPositions(0.4);
        vert.setDividerPositions(0.5);
        vert.setOrientation(Orientation.VERTICAL);

    }

//-----------_Getters-----------------------------
    public SplitPane getRootNode() {return this.vert; }

    public Label getMainlog() {return this.mainlog; }

    public ListView<DailyLog> getListView() {return this.list; }
    public StackPane getChartBox() {return this.lowBox;}

    //add log elements
    public DatePicker getLogDatePicker() {return this.datePicker; }
    public TextField getLogWeight() {return this.weight; }
    public TextField getLogSteps() {return this.steps; }
    public TextField getLogCals() {return this.calIntake; }
    public ComboBox<DailyLog.Activity> getLogActivity() {return this.activity; }
    public TextField getLogDuration() {return this.dur; }
    public Button getAddLog() {return this.addLog; }





    public void LogView() {

        //Left box
        VBox logLeftBox = new VBox(10);
        logLeftBox.setPadding(new Insets(0,0,5,0));
        logLeftBox.setAlignment(Pos.TOP_LEFT);

        // header
        Label logHeader = new Label("Most Recent Log");
        logHeader.setStyle("-fx-font-size: 16;" + "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-underline: false;" +
                "-fx-font-weight: bold;" + "-fx-border-color: #cfc4c4;" + "-fx-background-color: transparent;" +
                "-fx-border-radius: 15;" + "-fx-background-radius: 15;" + "-fx-padding: 5;");

        HBox logLeftSplitTop = new HBox(10);
        logLeftSplitTop.setMaxWidth(Double.MAX_VALUE);
        logLeftSplitTop.getChildren().add(logHeader);           //Add account label to hbox
        logLeftSplitTop.setStyle("-fx-padding: 0 0 5 0;" +
                "-fx-background-color: #c3b7b7;" + "-fx-alignment: center");

        mainlog = new Label();        //User log will be loaded into this label
        mainlog.setStyle("-fx-font-size: 18;" + "-fx-font-family: 'Segoe UI', 'Arial';" +
                "-fx-font-weight: normal;");
        mainlog.setAlignment(Pos.CENTER);

        logLeftBox.getChildren().addAll(logLeftSplitTop, mainlog);  //add to left box of log view


        //Vbox in splipane to hold logs - rightbar
        VBox rightBox = new VBox(10);
        rightBox.setPadding(new Insets(0,0, 5, 0));
        rightBox.setAlignment(Pos.TOP_LEFT);


        Label logTitle = new Label("All Logs...");     //title for rightbox
        logTitle.setStyle("-fx-font-size: 16;" + "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-underline: false;" +
                "-fx-font-weight: bold;" + "-fx-border-color: #cfc4c4;" + "-fx-background-color: transparent;" +
                "-fx-border-radius: 15;" + "-fx-background-radius: 15;" + "-fx-padding: 5;");
        HBox rightSplitTop = new HBox();

        rightSplitTop.setStyle("-fx-padding: 0 0 1 0;" + "-fx-background-color: #c3b7b7;" + "-fx-alignment: center");
        rightSplitTop.getChildren().add(logTitle);           //Add log title to hbox

        //Add log option----------
        HBox addLogView = new HBox(5);
        //create date picker
        datePicker = new DatePicker();
        datePicker.setEditable(false);                  //Prevent user from editing the text field of the date picker

        datePicker.setConverter(new StringConverter<LocalDate>() {      //convert date to for dd/MM/yy
            @Override
            public String toString(LocalDate date) {
                if (date != null)
                    return Elements.formatter.format(date);
                return  "";
            }
            @Override
            public LocalDate fromString(String string) {            //Can be ignored since textbox will be disabled
                return null;
            }
        });
        datePicker.setValue(LocalDate.now());           //show today's date by default
        datePicker.getEditor().setPrefColumnCount(8);
        //create textfields to get log info
        weight = Elements.createTextField("lbs", 5);
        steps = Elements.createTextField("Steps", 6);
        calIntake = Elements.createTextField("Calories", 6);
        activity = new ComboBox<>();        //drop down for workouts
        activity.setPromptText("Activity");
        activity.getItems().addAll(DailyLog.Activity.values()); //Load workout options
        dur = Elements.createTextField("mins", 5);

        Region spacer = new Region();               //create spacer to separate add log button
        HBox.setHgrow(spacer, Priority.ALWAYS);

        addLog = Elements.createButton("Add Log");  //create add log button
        addLog.setStyle("-fx-padding: 3 5 3 5");
        //add all to HBox
        addLogView.getChildren().addAll(datePicker, weight, steps, calIntake, activity,
                dur, spacer, addLog);       //---------------

        //Add ListView to hold logs--------------
        list = new ListView<>();        //Instantiate listview
        list.setStyle("-fx-font-size: 14;" + "-fx-font-family: 'Segoe UI', 'Arial';" +
                "-fx-font-weight: normal;");

        rightBox.getChildren().addAll(rightSplitTop, addLogView, list);      //Add logTitle, addlogView, and listview to right box
        list.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(list, Priority.ALWAYS);       //Fill vertically

        logSplitPane.getItems().addAll(logLeftBox, rightBox);       //Add left and right box to splitpane
        logSplitPane.setStyle("-fx-background-color: #f1eeee;");

        lowBox = new StackPane();       //will be used for Loading barchart

        vert.getItems().addAll(logSplitPane, lowBox);  //Add top splitpane and bottom pane to stackpane
    }


    public void clearAddLog() {
        getLogDatePicker().setValue(LocalDate.now());
        getLogWeight().clear();
        getLogSteps().clear();
        getLogCals().clear();
        getLogDuration().clear();

        getLogActivity().setValue(null);
        getLogActivity().setPromptText("Activity");
        getLogActivity().requestLayout();

        //Clear any lingering error styling
        Elements.clearErStyle(List.of(
                getLogDatePicker(),
                getLogWeight(),
                getLogSteps(),
                getLogCals(),
                getLogActivity(),
                getLogDuration()
        ));
    }

}
