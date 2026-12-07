package com.example.fitness_app_demo1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.xml.crypto.Data;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

// Spring 3 & 4
public class DbTest {

    private Database db;
    private Connection c;
    private UserManager manager;

    @BeforeEach
    void createAndConnect() throws SQLException {
        c = Database.getTestConnection();
        DbInit.init(c);
        db = Database.testDb();
        manager = new UserManager(db);



    }

    @AfterEach
    void endConnection() throws SQLException {
        if (!c.isClosed())
            c.close();
    }

    @Test
    void testConnection() {
        assertTrue(c != null);
    }

    @Test
    void testUserQueries() {
        User user = new User("testuser", "testPass1!", "test", "test",
                25, User.Gender.MALE, 67, 150, 140,
                "test1", "test2", "test3");
        assertNull(manager.validateUsernameDb(user.getUserName()));
        assertNotNull(manager.addUserDb(user));
        assertNotNull(manager.validateUsernameDb(user.getUserName()));
        assertTrue(manager.authenticateDb("testuser",
                "testPass1!").equals(user));

    }

    @Test
    void logGoalQueries() {
        User user = new User("testuser", "testPass1!", "test", "test",
                25, User.Gender.MALE, 67, 150, 140,
                "test1", "test2", "test3");
        DailyLog log = new DailyLog(user, LocalDate.now().minusDays(1), 148, 5500,
                1800, DailyLog.Activity.CYCLING, 30);

        assertNotNull(manager.addUserDb(user));
        assertNull(manager.addLogToDb(log));


        Goal goal = new Goal(user, 145, 135, LocalDate.now());

        DailyLog log2 = new DailyLog(user, LocalDate.now(), 140, 5500,
                1800, DailyLog.Activity.CYCLING, 30);

        assertNull(manager.addLogToDb(log2));
        assertNull(manager.addGoaToDb(goal));
        assertTrue(user.getActiveGoal().equals(goal));
    }

    @Test
    void testUpdatePassword() {
        User user = new User("testuser", "testPass1!", "test", "test",
                25, User.Gender.MALE, 67, 150, 140,
                "test1", "test2", "test3");

        assertNotNull(manager.addUserDb(user));
        assertTrue(manager.validateRecoveryAnswers("testuser",
                "test1", "test2", "test3"));
        assertTrue(manager.updatePassword("testuser", "testPass2!"));

    }


}
