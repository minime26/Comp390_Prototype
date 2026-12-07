package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/21       Mo          Created class
10/25       Mo          Cosmetic adjustments to UI


 */

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;


public class LoginView {
    //Use gridpane as the root node
    GridPane root = new GridPane(10,10);
    Controller c;               //Reference to main controller

    //Elements to track in controller
    TextField unameField;
    TextField passField;

    Button loginB;
    Button regB;
    Button forgot;

    //password recovery nodes
    TextField reUnameTf;
    TextField q1tf, q2tf, q3tf;

    PasswordField passTf, passTf2;


    Button reSubmitB, reBackB;

    //Constructor - accepts a reference to the main controller
    public LoginView(Controller c) {
        this.c = c;
        root.setStyle("-fx-border-color: #252525;" + "-fx-border-radius: 10;" +
                "-fx-background-color: #f1eeee;" + "-fx-background-radius: 10;");
        root.setAlignment(Pos.CENTER);
        buildLoginView();

    }

    //Getters-------------------------------------------------------
    public GridPane getRootNode() { return this.root; }
    public Controller getController() { return this.c; }

    public TextField getUserField() { return this.unameField; }
    public TextField getPassField() { return this.passField; }

    public Button getLoginButton(){ return this.loginB; }
    public  Button getRegButton() { return this.regB; }

    public Button getForgotB() {return this.forgot; }

    //---password recovery----------------
    public TextField getReUnameTf() {return this.reUnameTf; }
    public TextField getQ1tf() {return this.q1tf; }
    public TextField getQ2tf() {return this.q2tf; }
    public TextField getQ3tf() {return this.q3tf; }
    public Button getReSubmitB() {return this.reSubmitB; }
    public Button getReBackB() {return this.reBackB; }

    public TextField getRePassTf() { return this.passTf; }
    public TextField getRePassTf2() { return this.passTf2; }
//-------------------------------------------------------------------------

    public void buildLoginView() {
        //----Login fields
        Label username = new Label("Username:");
        username.setStyle("-fx-alignment: center-right;");  //Alight both labels to match the ":"
        Label pass = new Label("Password:");
        pass.setStyle("-fx-alignment: center-right;");
        //Text fields - width = 30
        unameField = new TextField();
        unameField.setPromptText("Enter your username");
        unameField.setStyle("-fx-border-radius: 10;" +"-fx-background-radius: 10;" + "-fx-pref-column-count: 30;");
        passField = new PasswordField();
        passField.setPromptText("Enter your password");
        passField.setStyle("-fx-border-radius: 10;" +"-fx-background-radius: 10;"+ "-fx-pref-column-count: 30;");

        //Add labels and fields to root
        root.add(username,0,0);     //Username: []
        root.add(unameField,1,0);
        root.add(pass,0,1);         //Password: []
        root.add(passField,1,1);

        //----Hbox for login/Create account button
        HBox h = new HBox(10);
        h.setPadding(new Insets(20));
        h.setAlignment(Pos.CENTER_RIGHT);               //Position to the bottom-right of the login fields

        loginB = new Button("Login");
        loginB.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");
        regB = new Button("Create Account");
        regB.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");
        forgot = new Button("Forgot Password");
        forgot.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");

        h.getChildren().addAll(loginB, regB, forgot);           //Add buttons to hbox
        root.add(h,1,2);

    }

    public void buildForgotPasswordView() {
        root.getChildren().clear();
        int row = 0;
        Label reUnameL = new Label("Username:");
        reUnameL.setStyle("-fx-alignment: center-right;");

        reUnameTf = new TextField();
        reUnameTf.setPromptText("Enter your username");
        reUnameTf.setStyle("-fx-border-radius: 10; -fx-background-radius: 10; -fx-pref-column-count: 30;");
        root.addRow(row, reUnameL,reUnameTf);     //username: [username]

        Label q1 = new Label(User.q1);
        q1tf = new TextField();
        q1tf.setPromptText("Answer");
        q1tf.setStyle("-fx-border-radius: 10; -fx-background-radius: 10; -fx-pref-column-count: 30;");
        root.addRow(++row, q1, q1tf);               //Q1: [Answer]

        Label q2 = new Label(User.q2);
        q2tf = new TextField();
        q2tf.setPromptText("Answer");
        q2tf.setStyle("-fx-border-radius: 10; -fx-background-radius: 10; -fx-pref-column-count: 30;");
        root.addRow(++row, q2, q2tf);               //Q2: [Answer]

        Label q3 = new Label(User.q3);
        q3tf = new TextField();
        q3tf.setPromptText("Answer");
        q3tf.setStyle("-fx-border-radius: 10; -fx-background-radius: 10; -fx-pref-column-count: 30;");
        root.addRow(++row, q3, q3tf);               //Q3: [Answer]      row = 4
        //----------------
        //----Hbox for submit/back  button
        HBox reH = new HBox(10);
        reH.setPadding(new Insets(20));
        reH.setAlignment(Pos.CENTER_RIGHT);               //Position to the bottom-right of the login fields

        reSubmitB = new Button("Submit");
        reSubmitB.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");

        reBackB = new Button("Back to Login");
        reBackB.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");
        reH.getChildren().addAll(reSubmitB, reBackB);

        root.add(reH, 1, row+25);        //(Submit) (Back to Login) on lower part of page

    }

    public void buildNewPassEntryView() {
        root.getChildren().clear();
        int row = 0;

        Label passL = new Label("Enter new password:");
        passTf = new PasswordField();
        passTf.setPromptText("Password");
        passTf.setStyle("-fx-border-radius: 10; -fx-background-radius: 10; -fx-pref-column-count: 30;");
        root.addRow(row, passL, passTf);

        Label passL2 = new Label("Re-enter new password:");
        passTf2 = new PasswordField();
        passTf2.setPromptText("Password");
        passTf2.setStyle("-fx-border-radius: 10; -fx-background-radius: 10; -fx-pref-column-count: 30;");
        root.addRow(++row, passL2, passTf2);


        //----Hbox for submit/back  button
        HBox reH = new HBox(10);
        reH.setPadding(new Insets(20));
        reH.setAlignment(Pos.CENTER_RIGHT);

        reSubmitB = new Button("Submit");
        reSubmitB.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");

        reBackB = new Button("Back to Login");
        reBackB.setStyle("-fx-border-radius: 15;" +"-fx-background-radius: 15;" + "-fx-font-size: 14;" +
                "-fx-font-family: 'Segoe UI', 'Arial';" + "-fx-font-weight: 600;" + "-fx-padding: 6 12");
        reH.getChildren().addAll(reSubmitB, reBackB);

        root.add(reH, 1, row+27);        //(Submit) (Back to Login) on lower part of page
    }



//Clear fields-------------------------------------------------------
    public void clearFields() {
        this.unameField.clear();
        this.passField.clear();
    }

    public void clearSecQfields() {
        this.reUnameTf.clear();
        this.q1tf.clear();
        this.q2tf.clear();
        this.q3tf.clear();
    }

    public void clearRePassFields() {
        if (passTf != null )
            passTf.clear();
        if (passTf2 != null)
            passTf2.clear();
    }




//--------------------------------Helper Methods----------------------------------------------



}
