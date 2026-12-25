package com.example.shootoutcontroller;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }

    @Test
    public void teamOneStartsWhenSelected() {
        ShootoutState state = new ShootoutState(1);

        assertEquals(1, state.team());
        state.record(0, false);
        assertEquals(0, state.team());
        for (int i = 1; i < 10; i++) state.record(i % 5, false);
        assertEquals(0, state.team());
    }

    @Test
    public void teamTwoStartsWhenSelected() {
        ShootoutState state = new ShootoutState(0);

        assertEquals(0, state.team());
        state.record(0, false);
        assertEquals(1, state.team());
        for (int i = 1; i < 10; i++) state.record(i % 5, false);
        assertEquals(1, state.team());
    }
}