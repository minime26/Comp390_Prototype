package com.example.fitness_app_demo1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {
    private User user;

    @BeforeEach
    void createUser() {
        user = new User("testuser", "testPass1!", "test", "test",
                25, User.Gender.MALE, 67, 150, 140,
                "test1", "test2", "test3");
    }

    @Test
    void userGettersSettersTest() {     //Spring 1 & 2
        assertEquals("testuser", user.getUserName());
        assertEquals("testPass1!", user.getPassword());
        assertNotNull(user.getActiveGoal());
        assertTrue(user.getLogs().isEmpty());
    }

    @Test       //Sprint 1 & 2
    void createAndAddLog() {    //check adding log updates apprpriate attributes
        DailyLog log = new DailyLog(user, LocalDate.now(), 148, 5500,
                1800, DailyLog.Activity.CYCLING, 30);
        user.addLog(log);

        assertTrue(!user.getLogs().isEmpty());
        assertEquals(user.getLatestLog(), log);
        assertEquals(log.getWeight(), user.getCurrWeight());
    }

    @Test
    void createAndAddGoal() {   //Sprint 3 & 4
        Goal goal = new Goal(user, 145, 135, LocalDate.now());
        user.setNewGoal(goal);
        DailyLog log = new DailyLog(user, LocalDate.now(), 140, 5500,
                1800, DailyLog.Activity.CYCLING, 30);
        user.addLog(log);

        assertEquals(user.getActiveGoal(), goal);
        assertTrue(Calculator.calcProgress(goal) > 0);
        assertEquals(goal.getCurrentWeight(), log.getWeight());
        assertTrue(user.getGoals().size() == 2);
    }


}
