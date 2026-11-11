package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/31       Mo          Created class
11/1        Mo          Added the rows of the form and submit/clear button
            Mo          created wrapper for the gridpane to center in scrollpane
11/11       Mo          Began to implement validation to textfields on user input



 */

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.List;

public class Registration {
    //Root pane - Gridpane
    private ScrollPane root = new ScrollPane();
    private StackPane center = new StackPane();     //wrapper pane
    private GridPane grid = new GridPane(10, 10);

    //record to save each row
    public record FormRow(Label label, TextField field, Label erLabel) {
    }

    //list to hold records of each row
    private final List<FormRow> formRows = new ArrayList<>();

    //top row with title of page
    HBox tbar;
    Label title;

    //submit button on bottom row
    HBox bottomRow = new HBox(10);
    private Button submitB;
    private Button clearB;


    //constructor
    public Registration() {

        grid.setStyle("-fx-border-color: #252525;" + "-fx-border-radius: 10;" +
                "-fx-background-color: #f1eeee;" + "-fx-background-radius: 10;");

        StackPane center = new StackPane(grid);     //wrap grid in a stackpane to center
        center.minWidthProperty().bind(root.widthProperty());   //bind grids width/height to root
        center.minHeightProperty().bind(root.heightProperty());
        root.setContent(center);        //add the wrapper to root
        grid.setPadding(new Insets(20, 5, 5, 20));

        loadForm();     //load form to UI
    }

    //Getters-------------------------

    public ScrollPane getRootNode() {
        return this.root;
    }    //return root

    public List<FormRow> getFormRows() {
        return this.formRows;
    } //return the form controls

    public Button getSubmitB() {
        return this.submitB;
    }

    public Button getClearB() {
        return this.clearB;
    }

    //------------------------------------

    //Create top row
    public void buildTopRow(int row) {
        tbar = new HBox(10);
        tbar.setStyle("-fx-padding: 0 0 0 0;" + "-fx-background-color: #c3b7b7;" +
                "-fx-alignment: center");

        tbar.setAlignment(Pos.CENTER);
        tbar.setMaxWidth(Double.MAX_VALUE);


        title = new Label("Create Account");
        title.setStyle("-fx-font-size: 16;" + "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-underline: false;" +
                "-fx-font-weight: bold;" + "-fx-border-color: transparent;" + "-fx-background-color: transparent;" +
                "-fx-border-radius: 15;" + "-fx-background-radius: 15;" + "-fx-padding: 5;" +
                "-fx-alignment: center;");

        tbar.getChildren().add(title);      //add title to top bar
        grid.add(tbar, 0, row);       //add top bar to grid
        GridPane.setHgrow(tbar, Priority.ALWAYS);
        GridPane.setColumnSpan(tbar, 3);        //span across all columns

    }

    public void loadForm() {
        int row = 0;

        buildTopRow(row);       //build top bar                                                 //0

        createField(++row, "Username:", "Enter your username");                 //1
        textFormat(formRows.get(row), "[a-zA-Z0-9_]*", "Only letters, numbers and " +
                                                    "underscores allowed.");
        //--------------------------
        createField(++row, "Password:", "Enter your password");                 //2
        textFormat(formRows.get(row), "[\\._!$#@&%a-zA-Z\\d]*", "Only letters, numbers and " +
                "following special characters allowed: ., _, !, $, #, @, &, %");
        //--------------------------
        createField(++row, "Confirm Password:", "Re-enter your password");      //3
        createField(++row, "First Name:", "Enter your first name");             //4
        createField(++row, "Last Name:", "Enter your last name");               //5
        createField(++row, "Age:", "Enter your age:");                          //6
        curRow = formRows.get(row);
        TextField age = (TextField) curRow.field();
        age.setTextFormatter(new TextFormatter<>(c -> {        //validate input one-by-one

            String text = c.getControlNewText();        //get input
            if (text.matches(Validate.intNum3_REGEX)) {       //check if its a number
                curRow.erLabel().setText("");          //reset error label and allow
                return c;
            } else {                                    //Otherwise, reject and display error
                curRow.erLabel().setText(Validate.ageMsg);
                return null;
            }
        }));

        createField(++row, "Gender:", "Select your gender");                    //7
        createField(++row, "Height (inches):", "Enter your height");            //8
        createField(++row, "Weight (lbs):", "Enter your weight");               //9

        //optional
        createField(++row, "Weight Goal (lbs):", "Enter your target weight");   //10

        buildBottomBar(row + 1);                                                              //11

    }


    //bottom row with submit button
    public void buildBottomBar(int row) {
        submitB = new Button("Submit");      //Create submit button
        submitB.setStyle("-fx-border-radius: 15;" + "-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");
        clearB = new Button("Clear");        //clear button
        clearB.setStyle("-fx-border-radius: 15;" + "-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");

        bottomRow.getChildren().addAll(clearB, submitB);      //add both buttons to hbox
        bottomRow.setAlignment(Pos.CENTER_RIGHT);        //center-left in the third column
        grid.add(bottomRow, 1, row);            //place hbox in column 1 with buttons
        GridPane.setColumnSpan(bottomRow, 2);       //Span hbox col 1 & 2
    }

    //create row using label prompt and field prompt
    public void createField(int row, String label, String fieldPrompt) {
        //get elements for the row
        List<Control> controls = Elements.createRegLabel(label, fieldPrompt);   //create labels and text field
        FormRow currentRow = new FormRow(
                (Label) controls.get(0), (TextField) controls.get(1), (Label) controls.get(2));

        formRows.add(currentRow);       //add row to list

        for (int i = 0; i < 3; i++) {        //add elements to the given row [label: TextField (error)]
            grid.add(controls.get(i), i, row);
        }
    }

    public void clear() {       //clear all fields
        for (FormRow row : this.formRows) {
            if (row.field() instanceof TextInputControl text)
                text.clear();      //clear field and error label
            ((Label) row.erLabel()).setText("");
        }
    }

    public static void textFormat(FormRow curRow, String regex, String erMsg) {

    TextField age = (TextField) curRow.field();
            age.setTextFormatter(new TextFormatter<>(c ->

    {        //validate input one-by-one
        String text = c.getControlNewText();        //get input
        if (text.matches(regex)) {       //check if it meets the username bounds
            curRow.erLabel().setText("");          //reset error label and allow
            return c;
        } else {                                    //Otherwise, reject and display error
            curRow.erLabel().setText(Validate.uNameMsg);
            return null;
        }
    }));
    }



}
