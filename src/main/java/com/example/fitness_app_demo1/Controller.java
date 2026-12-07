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
12/4        Mo          updated methods to update both logs and goals listview and related labels
                        added progress bar, bar chart, and line chart to respective page view
12/6        Mo          updated controller to updated bar chart, progress bar, and line graph
                        to sync with most recent data on each user changes
12/6        Mo          added password recovery feature using recovery Q/As
            Mo          added listener to goal listview to update summary and progress bar
                        based on selected goal



 */


import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Controller {

    //UserManager
    private final UserManager manager;

    //Reference to different screens
    private LoginView loginView;

    private Registration regView;

    private DashboardView dbView;
    private DbGoalView goalView;
    private DbLogView logView;


    //Attributes to determine active view/user
    private Stage stage;                    //Main stage
    private Scene scene;                    //Scene to add to
    private User user;                      //Current user;

    //account view components


    //Log view components
    private ObservableList<DailyLog> obLogs = FXCollections.observableArrayList();
    private LineChart<Number, Number> chart;    //line-chart for logs

    //goal view components
    private ObservableList<Goal> obGoals = FXCollections.observableArrayList();
    ProgressBar progress;

    //account view
    private BarChart<String, Number> goalsBarChart;       //progress-bar for goals

    //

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



        User test = manager.authenticateDb("test_user", "Password2026!");
        user = test;
        preload();
        switchToDashboard();    */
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

        //to password recovery screen
        view.getForgotB().setOnAction(e -> {    //on forgot click....
            view.buildForgotPasswordView();                //render pass-recovery screen
            passRecoveryListeners(view);                    //init recovery listeners
        });


    }
    //password recovery listeners
    public void passRecoveryListeners(LoginView view) {
        view.getRootNode().setOnMouseClicked( e -> {
            view.getRootNode().requestFocus();
        });


        view.getReBackB().setOnAction(e -> {   //on back click...
            switchToLogin();
        });

        //on submit click...
        view.getReSubmitB().setOnAction(e -> {
            boolean passed = verifyRecoveryAnswers();
            if (!passed) {      //if not passed, show error and return
                view.clearSecQfields();
                Elements.createErrorAlert("Invalid answers\nPlease try again.");
                return;
            }
            String username = view.getReUnameTf().getText();
            view.buildNewPassEntryView();       //if passed, show new pass entry screen
            newPassEntryListeners(view, username);
        });

    }



    public void newPassEntryListeners(LoginView view, String username) {
        view.getRootNode().setOnMouseClicked( e -> {
            view.getRootNode().requestFocus();
        });

        view.getReBackB().setOnAction(e -> {   //on back click...
            switchToLogin();
        });

        view.getReSubmitB().setOnAction(e -> {
            String p1 = view.getRePassTf() != null ? view.getRePassTf().getText() : "";
            String p2 = view.getRePassTf2() != null ? view.getRePassTf2().getText() : "";

            if (p1.isBlank() || p2.isBlank() || !p1.equals(p2)) {   //if black or does not match
                Elements.createErrorAlert("Password fields cannot be blank and must match.");
                view.clearRePassFields();
                return;
            }
            String valid = manager.validatePassword(p1);
            if (valid != null) {
                Elements.createErrorAlert(valid);   //alert if not a valid password
                view.clearRePassFields();
                return;
            }
            if (!manager.updatePassword(username, p1)) {
                Elements.createErrorAlert("Unable to update password.\n" +
                        "Please try again later.");
                view.clearRePassFields();
                return;
            }
            Elements.createInfoAlert("Password Recovery","Password changed Successfully!");
            view.clearRePassFields();
            switchToLogin();

    });



    }



//------Dashboard Listeners---------------------------------------------------------------------
    public void dbListeners() {
        dbView.getRootNode().setOnMouseClicked( e -> {
            dbView.getRootNode().requestFocus();
        });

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
            DailyLog newLog = createLog();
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

        //on add goal click....
        goalView.getAddGoal().setOnAction(e -> {
            Goal newGoal = createGoal();
            if (newGoal == null) {
                System.out.println("new goal is null");
                return;    //if not valid goal, return
            }

            String s = manager.addGoaToDb(newGoal);
            if (s != null) return;
            goalView.clearAddGoal();
            goalView.getMaingoal().setText(newGoal.Summary());
            updateChart();
            updateLogs();
        });

        //update progress bar and goal summary based on selected goal
        goalView.getListView().getSelectionModel().
                selectedItemProperty().
                addListener((obs, oldGoal, selectedGoal) -> {
                    if (selectedGoal == null) {
                        updateGoalUI(selectedGoal);
                    }
        });

        //on log view click... display the chosen view
        dbView.getViews().valueProperty().addListener((observable, oldValue, newValue) -> {
            if (Objects.equals(oldValue, newValue)) return; //if selection hasnt changed
            switch (newValue) {
                case "Profile":
                    dbView.getRootNode().setCenter(dbView.getVert());
                    break;
                case "Goals":
                    dbView.getRootNode().setCenter(goalView.getRootNode());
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
            User curr_user = validateRegistration();
            if (curr_user == null) {

                Platform.runLater(() -> regView.getRootNode().requestFocus()); // Retain focus on root pane
                return; // If validation failed, return
            }
            //if validation passed
            curr_user = manager.addUserDb(curr_user);          //add to db
            if (curr_user != null) {
                this.user = curr_user;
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

        //update account view
        dbView.getProfileLl().setText(user.toString());     //Load left box with user data
        dbView.getUsernameTl().setText(user.getUserName());  //Display username in top left
        //update log view
        logView = new DbLogView();              //init log view
        DailyLog latestLog = user.getLatestLog();
        logView.getMainlog().setText(latestLog != null ? latestLog.Summary() : "No logs yet.");
        logView.getListView().setItems(obLogs);              //Connect obLogs to list view
        //update goal view
        goalView = new DbGoalView();            //init goal view
        goalView.getMaingoal().setText(user.getActiveGoal().Summary());
        goalView.getListView().setItems(obGoals);       //connect obgoals to listview

        updateLogs();                                     //Load Obserablelist with user logs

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
        String ans1err = manager.validateSecurityAnswer(regView.getAns1());
        String ans2err = manager.validateSecurityAnswer(regView.getAns2());
        String ans3err = manager.validateSecurityAnswer(regView.getAns3());

        System.out.println("reached end of updating error.");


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
        Registration.setError(regView.getSec_q1(), ans1err);
        Registration.setError(regView.getSec_q2(), ans2err);
        Registration.setError(regView.getSec_q3(), ans3err);

        System.out.println("reached end of setting error.");        //for testing

    // 3. Stop and return null if any validation failed
        if (usernameErr!=null || passwordErr!=null || confirmPasswordErr!=null || fnameErr!=null ||
                lnameErr!=null || ageErr!=null || genderErr!=null || heightErr!=null ||
                weightErr!=null || goalErr!=null || ans1err!=null || ans2err!=null || ans3err!=null) {

            System.out.println("an error was enacted");         //for testing
            return null;
        }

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
        String a1 = regView.getAns1().trim();
        String a2 = regView.getAns2().trim();
        String a3 = regView.getAns3().trim();
        System.out.println("returning a user.");
        return new User(username, password, firstName, lastName, age, gender,
                height, weight, goal, a1, a2, a3);  //return user object to handler if successful
    }


    //Dashboard============================================================


    //--------------------------------------------------------------------------

    public void setUIlogs() {       //Updates ObserveableList with current user logs
        obLogs.setAll(user.getLogs());                  //Arraylist -> ObservableArrayList
        obGoals.setAll(user.getGoals());                //set goals in goal view

    }

    public void updateLogs() {
        if (user == null) {        //Check if user is null, clear logs
            obLogs.clear();
            obGoals.clear();
            return;
        }
        ListView<DailyLog> logview = logView.getListView();
        ListView<Goal> goalview = goalView.getListView();

        setUIlogs();            //Update Observable list

        int lastLog = obLogs.size() - 1;       //Show latest logs
        if (lastLog >= 0)
            Platform.runLater(() -> logview.scrollTo(lastLog));       //Run after UI loads
        int lastGoal = obGoals.size() - 1;       //Show latest logs
        if (lastGoal >= 0)
            Platform.runLater(() -> goalview.scrollTo(lastGoal));       //Run after UI loads

        //update user/log/goal
        dbView.profile.setText(user.toString());
        DailyLog latestLog = user.getLatestLog();
        logView.getMainlog().setText(latestLog != null ? latestLog.Summary() : "No logs yet.");
        goalView.getMaingoal().setText(user.getActiveGoal().Summary());
    }

    public void logOut() {

        user = null;                    //Set user to null
        switchToLogin();
        updateLogs();                   //Clear obLogs
        dbView = null;                  //Reset DB
        goalView = null;                //reset goalView
        logView = null;                 //reset logView

        chart = null;                   //reset logs line-chart
        progress = null;
        goalsBarChart = null;

    }

    public void loadChart() {       //load chart on the bottom of vert splitpane in dashboard
        if (user == null)
            throw new IllegalArgumentException("User cannot be null.");

        //line chart - logs view
        int logs = user.getLogs().size();
        int weeks = logs/7;
        int t;
        if (weeks <= 2)
            t = 1;
        else if (weeks <= 8)
            t = 3;
        else if (weeks <= 24)
            t = 10;
        else if (weeks <= 52)
            t = 15;
        else
            t = 30;

        if (chart == null) {            //create chart on first load
            NumberAxis xA = new NumberAxis();       //labels for the axis
            xA.setLabel("Day");
            xA.setTickUnit(t);
            NumberAxis yA = new NumberAxis();
            yA.setLabel("Weight (lbs)");
            chart = new LineChart<>(xA, yA);        //create new line chart
        }
        logView.getChartBox().getChildren().add(chart);        //add chart to the lower part of the vert splitpane

        //bar chart - goals view
        if (goalsBarChart == null) {
            CategoryAxis xA = new CategoryAxis();
            xA.setLabel("Goal Start Date");
            NumberAxis yA = new NumberAxis(0, 100, 10);
            yA.setLabel("Completion %");
            goalsBarChart = new BarChart<>(xA, yA);
        }
        dbView.getLowBox().getChildren().add(goalsBarChart);     //add barchart to lower splitpane box

        //progress bar - account view
        if (progress == null) {
            //show progress of current goal by default
            progress = new ProgressBar(Calculator.getProgressBarP(user.getActiveGoal()));
            String title = getProgressBarTitle(user.getActiveGoal(), goalView);
            goalView.getProgressBarTitle().setText(title);
            progress.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        }
        goalView.getProgressBox().getChildren().addAll(progress, goalView.getProgressBarTitle());

        updateChart();          //load chart

    }

    public void updateChart() {
        if (chart == null) return;
        //line chart
        chart.getData().clear();        //Clear previous data
        List<DataPoint<Integer, Double>> points = Calculator.getWeightPoints(user);      //get user data points
        //build new series
        XYChart.Series<Number, Number> weightSeries = new XYChart.Series<>();       //create new series
        weightSeries.setName("Weight Progress");

        for (DataPoint<Integer, Double> p : points) {        //get data point
            weightSeries.getData().add(new XYChart.Data<>(p.x(), p.y()));   //create new XYChart.Data(p.x, p.y) and add to series
        }
        chart.getData().add(weightSeries);      //add series to chart

        //bar chart
        goalsBarChart.getData().clear();
        List<DataPoint<String, Double>> barChartPts = Calculator.getBarChartPoints(user);
        XYChart.Series<String, Number> goalSeries = new XYChart.Series<>();
        for (DataPoint<String, Double> p : barChartPts) {
            goalSeries.getData().add(new XYChart.Data<>(p.x(), p.y()));     //(date, progress)
        }
        goalsBarChart.getData().add(goalSeries);

        //progressbar
        progress.setProgress(Calculator.getProgressBarP(user.getActiveGoal()));

    }
    //update goal UIs based on selected goal
    public void updateGoalUI(Goal goal) {
        if (goal == null) return;
        goalView.getMaingoal().setText(goal.Summary());
        progress.setProgress(Calculator.getProgressBarP(goal));
        getProgressBarTitle(goal, goalView);
    }
//===========login/recovery=============================
    public boolean verifyRecoveryAnswers() {
        String username = loginView.getReUnameTf()!= null? loginView.getReUnameTf().getText() : "";
        String a1 = loginView.getQ1tf() != null? loginView.getQ1tf().getText() : "";
        String a2 = loginView.getQ2tf() != null? loginView.getQ2tf().getText() : "";
        String a3 = loginView.getQ3tf() != null? loginView.getQ3tf().getText() : "";

        //check if all 3 answers provided
        if (a1.isBlank() || a2.isBlank() || a3.isBlank() || username.isBlank())
            return false;

        return manager.validateRecoveryAnswers(username, a1, a2, a3);

    }


//===================================================================
    //return a log after validating user input
    public DailyLog createLog() {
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


    public Goal createGoal() {
        if (goalView.getTargetWeight().getText() == null || goalView.getTargetWeight().getText().isBlank())
            return null;
        String in = goalView.getTargetWeight().getText();       //get input
        double weight = Double.parseDouble(in);     //parse to double
        return new Goal(user, user.getCurrWeight(), weight, LocalDate.now());   //return created goal
    }

//***************move to dashboard class******************
    //clear add log fields
    public void clearAddLog() {
        logView.clearAddLog();
    }






//---------------------------------Methods for testing only----------------------------------------------------------------

    //Preload data
    public void preload(){
        User p1 = user;

        LocalDate date = LocalDate.of(2026,10,1);
        LocalDate date1 = date.plusDays(1);
        LocalDate date2 = date.plusDays(2);
        LocalDate date3 = date.plusDays(3);


        //Create logs and add to user's profile
        DailyLog log1 = new DailyLog(p1, date1, 150, 5500, 2000,
                DailyLog.Activity.CYCLING, 25);
        DailyLog log2 = new DailyLog(p1, date2, 150, 6000, 1900,
                DailyLog.Activity.CYCLING, 25);
        DailyLog log3 = new DailyLog(p1, date3, 148, 6500, 1800,
                DailyLog.Activity.CYCLING, 25);
        p1.addLog(log1); p1.addLog(log2); p1.addLog(log3);      //Add logs

    }


    //set goal title
    public static String getProgressBarTitle(Goal goal, DbGoalView goalView) {
        int days = Calculator.dateDiff(goal.getStartDate(), LocalDate.now())+1;
        return String.format("Completion %% => %.1f lbs%n\t\t\tDay %d", goal.getTargetWeight(), days);
    }



}
