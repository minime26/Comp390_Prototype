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
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Controller {

    //UserManager
    private final UserManager manager;

    //Reference to different screens
    private LoginView loginView;

    private Registration regView;

    private DashboardView dbView;
    private DbLogView logView;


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
        manager = new UserManager();

    }

    //Constructor - accepts the main stage and manager
    public Controller (Stage stage, UserManager m) {

        loginView = new LoginView(this);           //Create a new Login view on start
        scene = new Scene(loginView.getRootNode(),1000,800);        //Add root node to Scene
        stage.setScene(scene);                                      //Sets scene to stage
        loginListeners(loginView);                   //Attach listeners/triggers
        Platform.runLater(() -> loginView.getRootNode().requestFocus());    //Retain focus on root pane
        this.manager = m;

        //Mock User for testing
        /*
        User test = new User("test_user", "Password2026!",  "test", "test",
                20, User.Gender.MALE, 66, 150, 140);
        System.out.println("Created User");
        if (manager.addUserDb(test) instanceof User) System.out.println("Added to db Successfully.");

         */

        User test = manager.authenticateDb("test_user", "Password2026!");
        if (test != null) System.out.println("User info loaded successfully");
    }


//-----------Login view listeners---------------------------
//-----Login Nodes-----------------------------------------------------------
/*      Label username: TextField unameField
        Label pass    :  TextField passField
                             Button "login"   Button "Create Account"
*/
    public void loginListeners(LoginView view) {

        view.loginB.setDefaultButton(true);     //set login as the default button on enter
        //On reg-click -> Registration page
        view.regB.setOnAction(e -> {
            //Switch to a new registration page
            switchToRegistration();       //create registration form and show
            loginView = null;

        } );


        //On login-click -> validate username/password and view DB
        view.loginB.setOnAction(e -> {
            String username = view.getUserField().getText();        //Get username and password
            String password = view.getPassField().getText();
            view.getPassField().clear();                                //Clear previously entered pass

            User login = manager.authenticateDb(username, password);        //load from database
            if (login == null) {    //on fail - alert user and return
                Elements.createErrorAlert("Invalid username or password.\nPlease try again.");
                Platform.runLater(() -> view.getRootNode().requestFocus());    //Retain focus on root pane
                return;
            }

            //On success - set current user and switch to dashboard
            this.user = login;
            switchToDashboard();          //Switch to DB view and load user info
            loginView = null;

        });

        view.getRootNode().setOnMouseClicked( e -> {
            view.getRootNode().requestFocus();
        });
    }

//------Dashboard Listeners---------------------------------------------------------------------
    public void dbListeners() {
        //Configure logout button
        dbView.getLogoutTb().setOnAction(e -> {
            if (Elements.createConfAlert("Confirm Logout:",
                    "Are you sure you want to log out?"))
                logOut();           //Reset dash and user reference, switch to login view
        });

        dbView.getRootNode().setOnMouseClicked( e -> {
            dbView.getRootNode().requestFocus();
        });

        //on add log click...
        logView.getAddLog().setOnAction(e -> {
            DailyLog newLog = addLog();
            if (newLog == null) return;     //Check for errors

            String s = manager.addLogToDb(newLog);
            if(s == null) {     //if added successfully
                clearAddLog();          //clear previous log input
                updateChart();          //update chart and load fresh logs
                updateLogs();
            }
            else {
                Elements.createErrorAlert(s);       //Display error prompt
            }
        });

        //on log view click...
        dbView.getViews().valueProperty().addListener((observable, oldValue, newValue) -> {
            if (oldValue == newValue) return;
            switch (newValue) {
                case "Profile":
                    dbView.getRootNode().setCenter(dbView.getVert());
                    break;
                case "Logs":
                    dbView.getRootNode().setCenter(logView.getRootNode());
                    break;
            }

        });

    }

//-----------Registration listeners---------------------------
    public void regListeners() {
        regView.getSubmitB().setDefaultButton(true);        //Set submit as default button
        regView.getClearB().setOnAction(e -> {      //handle clear button
            regView.clear();
            Platform.runLater(() -> regView.getRootNode().requestFocus());  //Retain focus on root pane
        });

        regView.getSubmitB().setOnAction(e -> {
            User user = validateRegistration();
            if (user == null) {
                Platform.runLater(() -> regView.getRootNode().requestFocus()); // Retain focus on root pane
                return; // If validation failed, return
            }
            //if validation passed
            user = manager.addUserDb(user);          //add to db
            if (user != null) {
                this.user = user;
                switchToDashboard();        //switch to dashboard
                regView = null;
            }
            else {
                Elements.createErrorAlert("An error has occured.\nPlease try again.");
            }
        });

    }



//-----------Switch views---------------------------
    public void switchToDashboard() {               //Switches to user Dashboard view
        dbView = new DashboardView(this);
        logView = new DbLogView();              //init log view
        logView.getListView().setItems(obLogs);              //Connect obLogs to list view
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
        regListeners();                     //Attach listeners/trigger
        Platform.runLater(() -> regView.getRootNode().requestFocus());  //Retain focus on root pane
    }













//-----------Helper Methods----------------------------------------------------

    //Registration========================================================*************************************************
    public User validateRegistration() {
    // 1. Run all validations - calls return null on success or error msg
        String usernameErr = manager.validateUsernameDb(regView.getUsernameInput());
        String passwordErr = manager.validatePassword(regView.getPasswordInput());
        String confirmPasswordErr = manager.validatePassword(regView.getPasswordInput(), regView.getPassword2Input());
        String fnameErr = manager.validateName(regView.getFirstNameInput());
        String lnameErr = manager.validateName(regView.getLastNameInput());
        String ageErr = manager.validateAge(regView.getAgeInput());
        String genderErr = (regView.getGenderInput() == null) ? "Gender selection is required." : null;
        String heightErr = manager.validateHeight(regView.getHeightInput());
        String weightErr = manager.validateWeight(regView.getWeightInput());
        String goalErr = manager.validateWeight(regView.getGoalInput());

    // 2. Update UI error labels for every row (clears old errors when null)
        Registration.setError(regView.getUsernameRow(), usernameErr);
        Registration.setError(regView.getPasswordRow(), passwordErr);
        Registration.setError(regView.getPassword2Row(), confirmPasswordErr);
        Registration.setError(regView.getFirstNameRow(), fnameErr);
        Registration.setError(regView.getLastNameRow(), lnameErr);
        Registration.setError(regView.getAgeRow(), ageErr);
        Registration.setError(regView.getGenderRow(), genderErr);
        Registration.setError(regView.getHeightRow(), heightErr);
        Registration.setError(regView.getWeightRow(), weightErr);
        Registration.setError(regView.getGoalRow(), goalErr);

    // 3. Stop and return null if any validation failed
        if (usernameErr!=null || passwordErr!=null || confirmPasswordErr!=null || fnameErr!=null ||
                lnameErr!=null || ageErr!=null || genderErr!=null || heightErr!=null ||
                weightErr!=null || goalErr!=null)
            return null;

    // 4. All inputs are guaranteed valid — safe to trim and parse
        String username = regView.getUsernameInput().trim();
        String password = regView.getPasswordInput();
        String firstName = regView.getFirstNameInput().trim();
        String lastName = regView.getLastNameInput().trim();
        int age = Calculator.parseInt(regView.getAgeInput());
        User.Gender gender = regView.getGenderInput();
        int height = Calculator.parseInt(regView.getHeightInput());
        double weight = Calculator.parseDouble(regView.getWeightInput());
        double goal = Calculator.parseDouble(regView.getGoalInput());

        return new User(username, password, firstName, lastName, age, gender,
                height, weight, goal);  //return user object to handler if successful
    }


    //Dashboard============================================================


    //--------------------------------------------------------------------------

    public void setUIlogs() {       //Updates ObserveableList with current user logs
        obLogs.setAll(user.getLogs());                  //Arraylist -> ObservableArrayList
    }

    public void updateLogs() {
        if (user == null) {        //Check if user is null, clear logs
            obLogs.clear();
            return;
        }
        ListView<DailyLog> view = logView.getListView();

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
        chart = null;                   //reset chart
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
        logView.getChartBox().getChildren().add(chart);        //add chart to the lower part of the vert splitpane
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
        LocalDate date = logView.getLogDatePicker().getValue();
        if (Calculator.dateDiff(user.getRegDate(), date) < 0) {
            Elements.applyErStyle(logView.getLogDatePicker());      //highlight red
            Elements.createErrorAlert("Date cannot be past the registration date.");
            return null;
        }
        Elements.clearErStyle(logView.getLogDatePicker());       //clear error style

        double weight;
        try {       //get weight
            weight = Double.parseDouble(logView.getLogWeight().getText());
        } catch (NumberFormatException e) {
            Elements.applyErStyle(logView.getLogWeight());
            Elements.createErrorAlert("Weight must be a valid number.");
            return null;
        }
        Elements.clearErStyle(logView.getLogWeight());

        int steps;
        try {       //get steps
            steps = Integer.parseInt(logView.getLogSteps().getText());
        } catch (NumberFormatException e) {
            Elements.applyErStyle(logView.getLogSteps());
            Elements.createErrorAlert("Steps must be a valid whole number.");
            return null;
        }
        Elements.clearErStyle(logView.getLogSteps());

        int cals;
        try {       //get calorie consumed
            cals = Integer.parseInt(logView.getLogCals().getText());
        } catch (NumberFormatException e) {
            Elements.applyErStyle(logView.getLogCals());
            Elements.createErrorAlert("Calories must be a valid whole number.");
            return null;
        }
        Elements.clearErStyle(logView.getLogCals());

        int dur = 0;
        DailyLog.Activity activity;

        if (logView.getLogActivity().getValue() != null) {       //check for activity input
            if (logView.getLogDuration().getText().isBlank() ||
                    !logView.getLogDuration().getText().matches("^[1-9]\\d*$")) {
                Elements.applyErStyle(logView.getLogDuration());
                Elements.createErrorAlert("Duration must be a positive number when an activity is selected.");
                return null;
            } else {        //get activity info if no error
                Elements.clearErStyle(logView.getLogActivity());
                Elements.clearErStyle(logView.getLogDuration());
                activity= logView.getLogActivity().getValue();
                dur = Integer.parseInt(logView.getLogDuration().getText());
                return new DailyLog(user, date, weight, steps, cals, activity, dur);    //return log with activity
            }
        }
        return new DailyLog(user, date, weight, steps, cals);       //return log without activity
    }

//***************move to dashboard class******************
    //clear add log fields
    public void clearAddLog() {
        logView.clearAddLog();
    }






//---------------------------------Methods for testing only----------------------------------------------------------------
/*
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
                    "Smith", 25, User.Gender.MALE, 68, 150, 130);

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
                    "Smith", 25, User.Gender.FEMALE, 62, 120, 110);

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


*/



}
