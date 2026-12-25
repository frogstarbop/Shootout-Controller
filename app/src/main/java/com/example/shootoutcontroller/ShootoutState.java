package com.example.shootoutcontroller;

import java.util.ArrayList;
import java.util.List;

public class ShootoutState {
    private final int startingTeam;

    public ShootoutState() {
        this(0);
    }

    public ShootoutState(int startingTeam) {
        this.startingTeam = startingTeam == 1 ? 1 : 0;
    }

    public static class Shot {
        public final int team, player;
        public boolean scored;
        Shot(int team, int player, boolean scored) {
            this.team = team;
            this.player = player;
            this.scored = scored;
        }
    }

    // Every shot in the order taken. Everything else is worked out from this, so edits just work
    public final List<Shot> shots = new ArrayList<>();

    /** Team (0 or 1) to shoot next. FIH: the starting team alternates each series of five. */
    public int team() {
        return (startingTeam + shots.size() / 10 + shots.size() % 10) % 2;
    }

    public void record(int player, boolean scored) {
        shots.add(new Shot(team(), player, scored));
    }

    public int goals(int team) {
        int total = 0;
        for (Shot s : shots) if (s.team == team && s.scored) total++;
        return total;
    }

    /** Has this player already gone in the current series? */
    public boolean used(int team, int player) {
        for (int i = shots.size() / 10 * 10; i < shots.size(); i++) {
            if (shots.get(i).team == team && shots.get(i).player == player) return true;
        }
        return false;
    }

    /** The shot in a given series and slot (0-4) for a team, or null if not taken yet. */
    public Shot shotAt(int series, int team, int slot) {
        for (int i = series * 10; i < Math.min(shots.size(), series * 10 + 10); i++) {
            if (shots.get(i).team == team && slot-- == 0) return shots.get(i);
        }
        return null;
    }

    /** Returns 0 or 1 for the winning team, or -1 if still undecided. */
    public int winner() {
        int[] taken = new int[2], goals = new int[2];
        // Replay in order, so an edit to an early shot is judged at the right moment
        for (Shot s : shots) {
            taken[s.team]++;
            if (s.scored) goals[s.team]++;
            if (taken[0] <= 5 && taken[1] <= 5) {
                if (goals[0] > goals[1] + 5 - taken[1]) return 0;
                if (goals[1] > goals[0] + 5 - taken[0]) return 1;
            } else if (taken[0] == taken[1] && goals[0] != goals[1]) {
                return goals[0] > goals[1] ? 0 : 1;
            }
        }
        return -1;
    }
}
