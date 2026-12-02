package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/31       Mo          Created class
11/1        Mo          Added the rows of the form and submit/clear button
            Mo          created wrapper for the gridpane to center in scrollpane



 */

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class Registration {
    //Root pane - Gridpane
    private ScrollPane root = new ScrollPane();
    private StackPane center = new StackPane();     //wrapper pane
    private GridPane grid = new GridPane(10, 10);

    //record to save each row
    public record FormRow(Label label, TextField field, Label erLabel) {}

    //list to hold records of each row
    private final List<FormRow> formRows = new ArrayList<>();

    //top row with title of page
    HBox tbar;
    Label title;

    //submit button on bottom row
    HBox bottomRow = new HBox(10);
    Button submit;
    Button clear;
    //TextFields
    TextField username;
    Label uNameErrLabel;
    TextField password;
    Label pswdErrLabel;
    TextField cpassword;
    Label cpswdErrLabel;
    TextField fName;
    Label fNameErrLabel;
    TextField lName;
    Label lNameErrLabel;
    TextField age;
    Label ageErrLabel;
    TextField gender;
    Label genderErrLabel;
    TextField height;
    Label heightErrLabel;
    TextField weight;
    Label weightErrLabel;

    //formfields


    TextField username;
    Label uNameErrLabel;

    TextField password;


    //constructor
    public Registration() {

        grid.setStyle("-fx-border-color: #252525;" + "-fx-border-radius: 10;" +
                "-fx-background-color: #f1eeee;" + "-fx-background-radius: 10;");

        StackPane center = new StackPane(grid);     //wrap grid in a stackpane to center
        center.minWidthProperty().bind(root.widthProperty());   //bind grids width/height to root
        center.minHeightProperty().bind(root.heightProperty());
        root.setContent(center);        //add the wrapper to root
        grid.setPadding(new Insets(20,5,5,20));

        loadForm();     //load form to UI
    }

    //Getters-------------------------

    public ScrollPane getRootNode() {return this.root; }    //return root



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

        buildTopRow(row);       //build top bar

        //creating fields and names
        username = (TextField) createField(++row, "Username:", "Enter your username");
        uNameErrLabel = formRows.get(row).erLabel();
        password = (TextField) createField(++row, "Password:", "Enter your password");
        pswdErrLabel = formRows.get(row).erLabel();
        cpassword = (TextField) createField(++row, "Confirm Password:", "Re-enter your password");
        cpswdErrLabel = formRows.get(row).erLabel();
        fName = (TextField) createField(++row, "First Name:", "Enter your first name");
        fNameErrLabel = formRows.get(row).erLabel();
        lName = (TextField) createField(++row, "Last Name:", "Enter your last name");
        lNameErrLabel = formRows.get(row).erLabel();
        age = (TextField) createField(++row, "Age:", "Enter your age:");
        ageErrLabel = formRows.get(row).erLabel();
        gender = (TextField) createField(++row, "Gender:", "Select your gender");
        genderErrLabel = formRows.get(row).erLabel();
        height = (TextField) createField(++row, "Height (inches):", "Enter your height");
        heightErrLabel = formRows.get(row).erLabel();
        weight = (TextField) createField(++row, "Weight (lbs):", "Enter your weight");
        weightErrLabel = formRows.get(row).erLabel();

        //optional
        createField(++row, "Weight Goal (lbs):", "Enter your target weight");

        buildBottomBar(row+1);

    }




    //bottom row with submit button
    public void buildBottomBar(int row) {
        submit = new Button("Submit");      //Create submit button
        submit.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");
        clear = new Button("Clear");        //clear button
        clear.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");

        bottomRow.getChildren().addAll(clear, submit);      //add both buttons to hbox
        bottomRow.setAlignment(Pos.CENTER_RIGHT);        //center-left in the third column
        grid.add(bottomRow, 1, row);            //place hbox in column 1 with buttons
        GridPane.setColumnSpan(bottomRow, 2);       //Span hbox col 1 & 2
    }

    //create row using label prompt and field prompt
    public Control createField(int row, String label, String fieldPrompt) {
        //get elements for the row
        List<Control> controls = Elements.createRegLabel(label, fieldPrompt);   //create labels and text field
        FormRow currentRow = new FormRow(
                (Label) controls.get(0), (TextField) controls.get(1), (Label) controls.get(2));

        formRows.add(currentRow);       //add row to list

        for (int i=0; i < 3 ; i++) {        //add elements to the given row [label: TextField (error)]
            grid.add(controls.get(i),i, row);
        }
        //return created fields
        return (Control) currentRow.field();
    }

    public void clearFields(){
        for(FormRow i : formRows ){
            i.field().clear();
            i.erLabel().setText("");
        }
    }

}
