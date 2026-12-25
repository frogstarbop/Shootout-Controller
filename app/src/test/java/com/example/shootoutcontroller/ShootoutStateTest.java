package com.example.shootoutcontroller;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ShootoutStateTest {

    @Test
    public void startingTeamAlternatesEveryFiveShotsAndEachNewSet() {
        assertSetOrder(0);
        assertSetOrder(1);
    }

    private void assertSetOrder(int startingTeam) {
        ShootoutState state = new ShootoutState(startingTeam);
        for (int shot = 0; shot < 20; shot++) {
            int set = shot / 10;
            int slot = shot % 10;
            int expectedTeam = (startingTeam + set + slot % 2) % 2;

            assertEquals(expectedTeam, state.team());
            state.record(slot / 2, false);
            assertEquals(expectedTeam, state.shots.get(shot).team);
        }
    }

    @Test
    public void defaultStateStartsWithTeamZero() {
        assertEquals(0, new ShootoutState().team());
    }

    @Test
    public void goalsAndShotLookupAreGroupedByTeamAndSet() {
        ShootoutState state = new ShootoutState();
        for (int shot = 0; shot < 10; shot++) {
            state.record(shot / 2, shot % 4 == 0);
        }

        assertEquals(3, state.goals(0));
        assertEquals(0, state.goals(1));
        for (int slot = 0; slot < 5; slot++) {
            assertEquals(0, state.shotAt(0, 0, slot).team);
            assertEquals(1, state.shotAt(0, 1, slot).team);
        }
        assertNull(state.shotAt(0, 0, 5));
        assertNull(state.shotAt(1, 0, 0));
    }

    @Test
    public void usedPlayersAreTrackedPerTeamAndResetForNextSet() {
        ShootoutState state = new ShootoutState();
        state.record(0, false);
        state.record(0, false);
        state.record(1, false);
        state.record(1, false);

        assertTrue(state.used(0, 0));
        assertTrue(state.used(1, 0));
        assertFalse(state.used(0, 2));

        for (int shot = 4; shot < 10; shot++) {
            state.record(shot / 2, false);
        }
        assertFalse(state.used(0, 0));
        assertTrue(state.used(1, 0));
    }

    @Test
    public void winnerIsDeclaredWhenARegulationComebackBecomesImpossible() {
        ShootoutState state = new ShootoutState();
        for (int shot = 0; shot < 8; shot++) {
            boolean scored = shot % 2 == 0 ? shot < 6 : shot < 4;
            state.record(shot / 2, scored);
        }
        assertEquals(-1, state.winner());

        state.record(4, true);
        assertEquals(0, state.winner());
    }

    @Test
    public void tiedRegulationContinuesUntilACompleteSuddenDeathPair() {
        ShootoutState state = new ShootoutState(1);
        for (int shot = 0; shot < 10; shot++) {
            state.record(shot / 2, true);
        }

        assertEquals(5, state.goals(0));
        assertEquals(5, state.goals(1));
        assertEquals(-1, state.winner());

        state.record(0, true);
        assertEquals(-1, state.winner());
        state.record(0, false);
        assertEquals(1, state.winner());
    }

    @Test
    public void winnerIsRecomputedAfterEditingARecordedResult() {
        ShootoutState state = new ShootoutState();
        for (int shot = 0; shot < 10; shot++) {
            state.record(shot / 2, false);
        }
        state.record(0, true);
        state.record(0, false);
        assertEquals(1, state.winner());

        state.shots.get(10).scored = false;
        assertEquals(-1, state.winner());
        state.shots.get(11).scored = true;
        assertEquals(0, state.winner());
    }
}
