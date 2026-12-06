package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/31       Mo          Created class
11/1        Mo          Added the rows of the form and submit/clear button
            Mo          created wrapper for the gridpane to center in scrollpane
11/11       Mo          Began to implement validation to textfields on user input
11/15       Mo          Added ref to ID and retrieve specific form-rows easily
                        Added char validation as user enters for specific fields
12/6        Mo          Adjusted textformatter to ignore unchanged inputs and display proper message


 */

import javafx.collections.ObservableArray;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Registration {
    //Root pane - ScrollPane
    private ScrollPane root = new ScrollPane();
    private StackPane center = new StackPane();     //center vbox
    private VBox wrapper = new VBox();              //wrapper for the form (grid)
    private GridPane grid = new GridPane(10, 10);

    //record to save each row
    public record FormRow(Label label, Control field, Label erLabel) {
    }

    //list to hold records of each row
    private final List<FormRow> formRows = new ArrayList<>();
    private FormRow usernameRow;
    private FormRow passwordRow;
    private FormRow password2Row;
    private FormRow fNameRow;
    private FormRow lNameRow;
    private FormRow ageRow;
    private FormRow genderRow;
    private FormRow heightRow;
    private FormRow weightRow;
    private FormRow goalRow;
    //security questions
    private FormRow sec_q1;
    private FormRow sec_q2;
    private FormRow sec_q3;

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

        grid.setPadding(new Insets(20, 15, 15, 20));

        loadForm();
        wrapper.setAlignment(Pos.TOP_CENTER);
        wrapper.getChildren().addAll(tbar, grid);

        center.getChildren().add(wrapper);
        StackPane.setAlignment(wrapper, Pos.CENTER);

        root.setFitToWidth(true);
        root.setContent(center);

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

    public VBox getWrapper() { return this.wrapper; }

    //--------get form fields---------------------------------
    public FormRow getUsernameRow() {
        return usernameRow;
    }
    public String getUsernameInput() {
        TextField tf = (TextField) usernameRow.field();
        return tf.getText();
    }

    public FormRow getPasswordRow() {
        return passwordRow;
    }
    public String getPasswordInput() {
        TextField tf = (TextField) passwordRow.field();
        return tf.getText();
    }

    public FormRow getPassword2Row() {return password2Row; }
    public String getPassword2Input() {
        TextField tf = (TextField) password2Row.field();
        return tf.getText();
    }


    public FormRow getFirstNameRow() {
        return fNameRow;
    }
    public String getFirstNameInput() {
        TextField tf = (TextField) fNameRow.field();
        return tf.getText();
    }

    public FormRow getLastNameRow() {
        return lNameRow;
    }
    public String getLastNameInput() {
        TextField tf = (TextField) lNameRow.field();
        return tf.getText();
    }

    public FormRow getAgeRow() {
        return ageRow;
    }
    public String getAgeInput() {
        TextField tf = (TextField) ageRow.field();
        return tf.getText();
    }

    public FormRow getGenderRow() {
        return genderRow;
    }
    public User.Gender getGenderInput() {
        ComboBox<User.Gender> option = (ComboBox<User.Gender>) genderRow.field();
        return option.getValue();
    }

    public FormRow getHeightRow() {
        return heightRow;
    }
    public String getHeightInput() {
        TextField tf = (TextField) heightRow.field();
        return tf.getText();
    }

    public FormRow getWeightRow() {
        return weightRow;
    }
    public String getWeightInput() {
        TextField tf = (TextField) weightRow.field();
        return tf.getText();
    }

    public FormRow getGoalRow() {
        return goalRow;
    }
    public String getGoalInput() {
        TextField tf = (TextField) goalRow.field();
        return tf.getText();
    }

    public FormRow getSec_q1() {return sec_q1;}
    public String getAns1() {
        TextField tf = (TextField) sec_q1.field();
        return tf.getText();
    }
    public FormRow getSec_q2() {return sec_q2;}
    public String getAns2() {
        TextField tf = (TextField) sec_q2.field();
        return tf.getText();
    }
    public FormRow getSec_q3() {return sec_q3;}
    public String getAns3() {
        TextField tf = (TextField) sec_q3.field();
        return tf.getText();
    }

    //-------Mutators-----------------------------

    public static void setError(FormRow row, String errMsg) {   //set error message for a specific row
        if (row == null)
            throw new IllegalArgumentException("Invalid field or message");
        row.erLabel().setText(errMsg == null ? "" : errMsg);

    }


    public static void clearError(FormRow row) {      //clear error
        if (row == null)
            throw new IllegalArgumentException("Invalid field");
        row.erLabel().setText("");     //clear error
    }



//------------------------------------

    //Create top row
    public void buildTopRow() {
        tbar = new HBox(10);
        tbar.setStyle("-fx-padding: 0 0 0 0;" + "-fx-background-color: #c3b7b7;" +
                "-fx-alignment: center");

        tbar.setAlignment(Pos.CENTER);
        tbar.setMaxWidth(Double.MAX_VALUE);


        title = new Label("Create Account");
        title.setStyle("-fx-font-size: 16;" + "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-underline: false;" +
                "-fx-font-weight: bold;" + "-fx-border-color: transparent;" + "-fx-background-color: transparent;" +
                "-fx-border-radius: 5;" + "-fx-background-radius: 5;" + "-fx-padding: 5;" +
                "-fx-alignment: center;");

        tbar.getChildren().add(title);      //add title to top bar

    }

    public void loadForm() {
        buildTopRow();       //build top bar in the vbox

        int row = 0;

        usernameRow = createField(row, "Username:", "Enter your username");                 //0
        textFormat(formRows.get(row), "[a-zA-Z0-9_]*", "Only letters, numbers and " +
                                                    "underscores allowed.");
        //--------------------------
        passwordRow = createField(++row, "Password:", "Enter your password");                 //1
        textFormat(formRows.get(row), "[\\._!$#@&%a-zA-Z\\d]*", "Only letters, numbers and " +
                "following special characters allowed: ., _, !, $, #, @, &, %");

        password2Row = createField(++row, "Confirm Password:", "Re-enter your password");      //2
        //--------------------------

        fNameRow = createField(++row, "First Name:", "Enter your first name");             //3
        lNameRow = createField(++row, "Last Name:", "Enter your last name");               //4
        //-----------------age - only allow numbers
        ageRow = createField(++row, "Age:", "Enter your age:");                          //5
        textFormat(formRows.get(row), Validate.intNum3_REGEX, Validate.ageMsg);     //restrict to only ints
        //--------------------------Gender - combobox > [User.Gender]
        Label genderPrmt = Elements.createRegPromptLabel("Gender:");        //create label for gender prompt
        ComboBox<User.Gender> genderOptions = new ComboBox<>();             //create new combobox to hold gender options
        genderOptions.getItems().setAll(User.Gender.values());
        genderOptions.setPromptText("Select your gender");
        genderRow = createField(++row, "Gender:", genderOptions);                                       //6
        //------------------
        heightRow = createField(++row, "Height (inches):", "Enter your height");            //7
        textFormat(formRows.get(row), Validate.intNum3_REGEX, Validate.heightMsg);     //restrict to only ints
        //------------------
        weightRow = createField(++row, "Weight (lbs):", "Enter your weight");               //8
        textFormat(formRows.get(row), Validate.dblNum4_REGEX, Validate.weightMsg);

        //------------------enter goal on reg
        goalRow = createField(++row, "Weight Goal (lbs):", "Enter your target weight");   //9
        textFormat(formRows.get(row), Validate.dblNum4_REGEX, Validate.weightMsg);

        //password recovery fields
        Label passRecovery = new Label("Security questions for password recovery");
        passRecovery.setStyle("-fx-font-weight: bold");
        GridPane.setColumnSpan(passRecovery, 2);
        grid.add(passRecovery, 0, ++row);

        sec_q1 = createField(++row,User.q1, "Answer");
        sec_q2 = createField(++row,User.q2, "Answer");
        sec_q3 = createField(++row,User.q3, "Answer");

        buildBottomBar(row + 1);                                                              //10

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

    }

    //create row using label prompt and field prompt
    public FormRow createField(int row, String label, String fieldPrompt) {
        //get elements for the row
        List<Control> controls = Elements.createRegLabel(label, fieldPrompt);   //create labels and text field
        FormRow currentRow = new FormRow(
                (Label) controls.get(0), (TextField) controls.get(1), (Label) controls.get(2));

        formRows.add(currentRow);       //add row to list

        for (int i = 0; i < 3; i++) {        //add elements to the given row [label: TextField (error)]
            grid.add(controls.get(i), i, row);
        }
        return currentRow;
    }

    //create row using Lable | Control | field prompt[black]
    public FormRow createField(int row, String label, Control control) {
        Label l = Elements.createRegPromptLabel(label);
        Control c = control;
        Label errLabel = new Label(" ");        //Potential error field
        errLabel.setStyle("-fx-text-fill: red");

        FormRow currentRow = new FormRow(l, c, errLabel);
        formRows.add(currentRow);      //add controls

        grid.add(currentRow.label(), 0, row);
        grid.add(currentRow.field(), 1, row);
        grid.add(currentRow.erLabel(), 2, row);

        return currentRow;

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
        if (!c.isContentChange()) {
            return c; // Ignore selection changes
        }
        String text = c.getControlNewText();        //get input
        if (text.matches(regex)) {       //check if it meets the username bounds
            curRow.erLabel().setText("");          //reset error label and allow
            return c;
        } else {                                    //Otherwise, reject and display error
            curRow.erLabel().setText(erMsg);
            return null;
        }
    }));
    }



}
