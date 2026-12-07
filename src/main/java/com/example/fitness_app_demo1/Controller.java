package com.example.fitness_app_demo1;

/*
Edits:
Date        Name        Edits
====        ====        ========================================
10/19       Mo          Created class, constructor takes main stage and sets scene to the the login view
10/24       Mo          Adjusted switchTo methods to return an object of the view
                        Added instance fields to set up triggers for login/DB
10/25       Mo          Added listers/triggers for logout and to retain focus on root pane when user clicks away.
10/25       Mo          Added second constructor to accept a UserManager

 */


import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;

public class Controller {

    //Reference to different screens
  //  private final UserManager manager;

    private LoginView loginView;
    private DashboardView dbView;
    private Registration regView;


    //Attributes to determine active view/user
    private Stage stage;                    //Main stage
    private Scene scene;                    //Scene to add to
    private User user;                      //Current user;

    //Fields - Dashboard
    private ObservableList<DailyLog> obLogs = FXCollections.observableArrayList();
    private LineChart<Number, Number> chart;

    //Constructor - accepts the main stage and creates a loginScene
    public Controller (Stage stage) {

        loginView = new LoginView(this);           //Create a new Login view on start
        scene = new Scene(loginView.getRootNode(),1000,800);        //Add root node to Scene
        stage.setScene(scene);                                      //Sets scene to stage
        loginListeners(loginView);                   //Attach listeners/triggers
        Platform.runLater(() -> loginView.getRootNode().requestFocus());    //Retain focus on root pane
    //    manager = new UserManager();
    }
/*
    //Constructor - accepts the main stage and manager
    public Controller (Stage stage, UserManager m) {

        loginView = new LoginView(this);           //Create a new Login view on start
        scene = new Scene(loginView.getRootNode(),1000,800);        //Add root node to Scene
        stage.setScene(scene);                                      //Sets scene to stage
        loginListeners(loginView);                   //Attach listeners/triggers
        Platform.runLater(() -> loginView.getRootNode().requestFocus());    //Retain focus on root pane
        this.manager = m;
    }

*/
//-----------Login view listeners---------------------------
//-----Login Nodes-----------------------------------------------------------
/*      Label username: TextField unameField
        Label pass    :  TextField passField
                             Button "login"   Button "Create Account"
*/
    public void loginListeners(LoginView view) {
        //On reg-click -> Registration page
        view.regB.setOnAction(e -> {
            //Switch to a new registration page
            switchToRegistration();       //create registration form and show

        } );


        //On login-click -> validate username/password and view DB
        view.loginB.setOnAction(e -> {
                String username = view.unameField.getText();        //Get username and password
                //String pass = view.passField.getText();
                view.clearFields();                                 //Clear previously entered fields
                //Call methods in UserManager to verify username
                //this.user = verified user
                //If/oncer username verified, switch dashboard and load user info

                user = preload(username);           //===Preload user for **testing**
                //Login to user dashboard
                switchToDashboard();          //Switch to DB view and load user info
        });

        view.getRootNode().setOnMouseClicked( e -> {
            view.getRootNode().requestFocus();
        });
    }

    
//-----------Registration view listeners---------------------------
//-----Registration Nodes-----------------------------------------------------------
/*      Label Username: TextField username
        Label Password:  TextField password
        Label Confirm Password: TextField cpassword
        Label First Name: TextField fName
        Label Last Name: TextField lName
        Label Age: TextField age
        Label Gender: Textfield gender
        Label Height (inches): TextField height
        Label Weight (lbs): TextField weight
                             Button "clear"   Button "submit"
*/
    public void regListeners(){
        //on Clear click -> clear all textFields
        regView.clear.setOnAction(e ->{
            regView.clearFields();
        });

        //on Submit click validate textFields(send to UserManager) and view DB
        regView.submit.setOnAction(e ->{
            
            String username = regView.username.getText();
            if(username.isBlank()){
                regView.uNameErrLabel.setText("username is required");
            }
            try{
                Validation.checkUsername(username);
                regView.uNameErrLabel.setText("");

            } catch(IllegalArgumentException s){
                regView.uNameErrLabel.setText(s.getMessage());

            }


            String password = regView.password.getText();
            if(password.isBlank()){
                regView.pswdErrLabel.setText("password is required");
            }
            try{
                Validation.checkPassword(password);
                regView.pswdErrLabel.setText("");
            }catch(IllegalArgumentException s){
                regView.pswdErrLabel.setText(s.getMessage());
            }

            String cpassword = regView.cpassword.getText();
            if(cpassword.isBlank()){
                regView.cpswdErrLabel.setText("confirmed password is required");
            }
            try{
                Validation.checkPassword(cpassword);
                regView.cpswdErrLabel.setText("");
            }catch(IllegalArgumentException s){
                regView.cpswdErrLabel.setText(s.getMessage());
            }

            String fName = regView.fName.getText();
            if(fName.isBlank()){
                regView.fNameErrLabel.setText("first name is required");
            }
            try{
                Validation.checkName(fName);
                regView.fNameErrLabel.setText("");
            }catch(IllegalArgumentException s){
                regView.fNameErrLabel.setText(s.getMessage());
            }

            String lName = regView.lName.getText();
            if(lName.isBlank()){
                regView.lNameErrLabel.setText("last name is required");
            } 
            try{
                Validation.checkName(lName);
                regView.lNameErrLabel.setText("");
            }catch(IllegalArgumentException s){
                regView.lNameErrLabel.setText(s.getMessage());
            }

            String age = regView.age.getText();
            if(age.isBlank()){
                regView.ageErrLabel.setText("age is required");
            }
            try{
                Validation.checkAge(age);
                regView.ageErrLabel.setText("");
            }catch(IllegalArgumentException s){
                regView.ageErrLabel.setText(s.getMessage());
            }

            String gender = regView.gender.getText();
            if(gender.isBlank()){
                regView.genderErrLabel.setText("gender is required");
            }try{
                Validation.checkGender(gender);
                regView.genderErrLabel.setText("");
            }catch(IllegalArgumentException s){
                regView.genderErrLabel.setText(s.getMessage());
            }

            String height = regView.height.getText();
            if(height.isBlank()){
                regView.heightErrLabel.setText("height is required");
            }
            try{
                Validation.checkHeight(height);
                regView.heightErrLabel.setText("");
            }catch(IllegalArgumentException s){
                regView.heightErrLabel.setText(s.getMessage());
            }

            String weight = regView.weight.getText();
            if(weight.isBlank()){
                regView.weightErrLabel.setText("weight is required");
            }try{
                Validation.checkWeight(weight);
                regView.weightErrLabel.setText("");
            }catch(IllegalArgumentException s){
                regView.weightErrLabel.setText(s.getMessage());
            }

            if(isEmpty_Reg()){
                //send info to user manager
            }

        });
    }



//-----------Switch views---------------------------
    public void switchToDashboard() {               //Switches to user Dashboard view
        dbView = new DashboardView(this);
        dbView.getListView().setItems(obLogs);              //Connect obLogs to list view
        updateLogs();                                     //Load Obserablelist with user logs
        dbView.getProfileLl().setText(user.toString());     //Load left box with user data
        dbView.getUsernameTl().setText(user.getUserName());  //Display username in top left
        scene.setRoot(dbView.getRootNode());                //set Scene to dashboard view
        loadChart();                                        //load chart based on user data
        dbListeners();                                      //Set up listeners/triggers
        Platform.runLater(() -> dbView.getRootNode().requestFocus());    //Retain focus on root pane
    }

    public void switchToLogin() {                   //Switches to user login screen
        loginView = new LoginView(this);
        scene.setRoot(loginView.getRootNode());
        loginListeners(loginView);                   //Attach listeners/triggers
        Platform.runLater(() -> loginView.getRootNode().requestFocus());    //Retain focus on root pane
    }

    public void switchToRegistration() {
        regView = new Registration();       //Create new reg view
        scene.setRoot(regView.getRootNode());
        //regListeners()....
        Platform.runLater(() -> regView.getRootNode().requestFocus());  //Retain focus on root pane
    }













//-----------Helper Methods----------------------------------------------------

    //Dashboard


    //------Dashboard Listeners--------------------
    public void dbListeners() {
        //Configure logout button
        dbView.getLogoutTb().setOnAction(e -> {
            logOut();           //Reset DB and user reference, switch to login view
        });

        dbView.getRootNode().setOnMouseClicked( e -> {
            dbView.getRootNode().requestFocus();
        });

        //on add log click...
        dbView.getAddLog().setOnAction(e -> {
            DailyLog newLog = addLog();
            if (newLog == null) return;     //Check for errors

            user.addLog(newLog);        //add to user
            clearAddLog();          //clear previous log input

            updateChart();          //update chart and load fresh logs
            updateLogs();
        });

    }

    //--------------------------------------------------------------------------

    public void setUIlogs() {       //Updates ObserveableList with current user logs
        obLogs.setAll(user.getLogs());                  //Arraylist -> ObservableArrayList
    }

    public void updateLogs() {
        if (user == null) {        //Check if user is null, clear logs
            obLogs.clear();
            return;
        }
        ListView<DailyLog> view = dbView.getListView();

        setUIlogs();            //Update Observable list

        int last = obLogs.size() - 1;       //Show latest logs
        if (last >= 0)
            Platform.runLater(() -> view.scrollTo(last));       //Run after UI loads
    }

    public void logOut() {
        user = null;                    //Set user to null
        switchToLogin();
        updateLogs();                   //Clear obLogs
        dbView = null;                  //Reset DB
    }

    public void loadChart() {       //load chart on the bottom of vert splitpane in dashboard
        if (user == null)
            throw new IllegalArgumentException("User cannot be null.");

        if (chart == null) {            //create chart on first load
            NumberAxis xA = new NumberAxis();       //labels for the axis
            xA.setLabel("Day");
            NumberAxis yA = new NumberAxis();
            yA.setLabel("Weight (lbs)");
            chart = new LineChart<>(xA, yA);        //create new line chart
        }
        updateChart();          //load chart
        dbView.getLowBox().getChildren().add(chart);        //add chart to the lower part of the vert splitpane
    }

    public void updateChart() {
        if (chart == null) return;

        chart.getData().clear();        //Clear previous data
        List<DataPoint> points = Calculator.getWeightPoints(user);      //get user data points

        //build new series
        XYChart.Series<Number, Number> weightSeries = new XYChart.Series<>();       //create new series
        weightSeries.setName("Weight Progress");

        for (DataPoint p : points) {        //get data point
            weightSeries.getData().add(new XYChart.Data<>(p.x(), p.y()));   //create new XYChart.Data(p.x, p.y) and add to series
        }
        chart.getData().add(weightSeries);      //add series to chart
    }


    //return a log after validating user input
    public DailyLog addLog() {
        LocalDate date = dbView.getLogDatePicker().getValue();
        if (Calculator.dateDiff(user.getRegDate(), date) < 0) {
            Elements.applyErStyle(dbView.getLogDatePicker());      //highlight red
            Elements.createErrorAlert("Date cannot be past the registration date.");
            return null;
        }
        Elements.clearErStyle(dbView.getLogDatePicker());       //clear error style

        double weight;
        try {       //get weight
            weight = Double.parseDouble(dbView.getLogWeight().getText());
        } catch (NumberFormatException e) {
            Elements.applyErStyle(dbView.getLogWeight());
            Elements.createErrorAlert("Weight must be a valid number.");
            return null;
        }
        Elements.clearErStyle(dbView.getLogWeight());

        int steps;
        try {       //get steps
            steps = Integer.parseInt(dbView.getLogSteps().getText());
        } catch (NumberFormatException e) {
            Elements.applyErStyle(dbView.getLogSteps());
            Elements.createErrorAlert("Steps must be a valid whole number.");
            return null;
        }
        Elements.clearErStyle(dbView.getLogSteps());

        int cals;
        try {       //get calorie consumed
            cals = Integer.parseInt(dbView.getLogCals().getText());
        } catch (NumberFormatException e) {
            Elements.applyErStyle(dbView.getLogCals());
            Elements.createErrorAlert("Calories must be a valid whole number.");
            return null;
        }
        Elements.clearErStyle(dbView.getLogCals());

        int dur = 0;
        DailyLog.Activity activity;

        if (dbView.getLogActivity().getValue() != null) {       //check for activity input
            if (dbView.getLogDuration().getText().isBlank() ||
                    !dbView.getLogDuration().getText().matches("^[1-9]\\d*$")) {
                Elements.applyErStyle(dbView.getLogDuration());
                Elements.createErrorAlert("Duration must be a positive number when an activity is selected.");
                return null;
            } else {        //get activity info if no error
                Elements.clearErStyle(dbView.getLogActivity());
                Elements.clearErStyle(dbView.getLogDuration());
                activity= dbView.getLogActivity().getValue();
                dur = Integer.parseInt(dbView.getLogDuration().getText());
                return new DailyLog(user, date, weight, steps, cals, activity, dur);    //return log with activity
            }
        }
        return new DailyLog(user, date, weight, steps, cals);       //return log without activity
    }


    //clear add log fields
    public void clearAddLog() {
        dbView.getLogDatePicker().setValue(LocalDate.now());
        dbView.getLogWeight().clear();
        dbView.getLogSteps().clear();
        dbView.getLogCals().clear();
        dbView.getLogDuration().clear();

        dbView.getLogActivity().setValue(null);
        dbView.getLogActivity().setPromptText("Activity");
        dbView.getLogActivity().requestLayout();

        //Clear any lingering error styling
        Elements.clearErStyle(List.of(
                dbView.getLogDatePicker(),
                dbView.getLogWeight(),
                dbView.getLogSteps(),
                dbView.getLogCals(),
                dbView.getLogActivity(),
                dbView.getLogDuration()
        ));
    }






//---------------------------------Methods for testing only----------------------------------------------------------------

    //Preload data
    public User preload(String username){
        int p = Character.getNumericValue(username.charAt(username.length()-1));        //get the correct profile
        LocalDate date = LocalDate.of(2026,10,1);
        LocalDate date1 = date.plusDays(1);
        LocalDate date2 = date.plusDays(2);
        LocalDate date3 = date.plusDays(3);

        if (p == 1) {
            //Create user
            User p1 = new User(username, date, "John",
                    "Smith", 25, "Female", 68, 150, 130);

            //Create logs and add to user's profile
            DailyLog log1 = new DailyLog(p1, date1, 150, 5500, 2000,
                    DailyLog.Activity.CYCLING, 25);
            DailyLog log2 = new DailyLog(p1, date2, 150, 6000, 1900,
                    DailyLog.Activity.CYCLING, 25);
            DailyLog log3 = new DailyLog(p1, date3, 148, 6500, 1800,
                    DailyLog.Activity.CYCLING, 25);
            p1.addLog(log1); p1.addLog(log2); p1.addLog(log3);      //Add logs
            return p1;
        }
        else
        {
            //Create user
            User p2 = new User(username, date, "Jane",
                    "Smith", 25, "Female", 62, 120, 110);

            //Create logs and add to user's profile
            DailyLog log1 = new DailyLog(p2, date1, 120, 5500, 2000,
                    DailyLog.Activity.CYCLING, 25);
            DailyLog log2 = new DailyLog(p2, date2, 120, 6000, 1900,
                    DailyLog.Activity.CYCLING, 25);
            DailyLog log3 = new DailyLog(p2, date3, 119, 6500, 1800,
                    DailyLog.Activity.CYCLING, 25);
            p2.addLog(log1); p2.addLog(log2); p2.addLog(log3);      //Add logs
            return p2;
        }
    }

    public boolean isEmpty_Reg(){
        if(regView.uNameErrLabel.getText().equals("") && 
        regView.pswdErrLabel.getText().equals("") && 
        regView.cpswdErrLabel.getText().equals("") && 
        regView.fNameErrLabel.getText().equals("") && 
        regView.lNameErrLabel.getText().equals("") && 
        regView.ageErrLabel.getText().equals("") && 
        regView.genderErrLabel.getText().equals("") && 
        regView.heightErrLabel.getText().equals("") && 
        regView.weightErrLabel.getText().equals("")){
            return true;
        }return false;
    }






}
