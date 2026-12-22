package com.example.shootoutcontroller;

public class ShootoutState {
    //List for the amount of shots taken by each team
    public final int[] taken = new int[2];
    //List for the amount of goals scored by each team
    public final int[] goals = new int[2];
    //List of players that have been used in each teanm
    public final boolean[][] used = new boolean[2][5];
    //Current team
    public int team = 0; // 0 = Team 1, 1 = Team 2

    /*
    Record a player's shot result
     */
    public void record(int player, boolean scored) {
        used[team][player] = true;
        taken[team]++;
        if (scored) goals[team]++;
        // All five have had a go, so they're all available again
        if (taken[team] % 5 == 0) used[team] = new boolean[5];
        // the starting team alternates each series of five, so whoever
        // shot last in this series also shoots first in the next one
        boolean seriesOver = taken[0] == taken[1] && taken[0] % 5 == 0;
        if (!seriesOver) team = 1 - team;
    }

    /** Returns 0 or 1 for the winning team, or -1 if still undecided. */
    public int winner() {
        if (taken[0] <= 5 && taken[1] <= 5) {
            // Win once the other team can't catch up with its remaining shots
            if (goals[0] > goals[1] + 5 - taken[1]) return 0;
            if (goals[1] > goals[0] + 5 - taken[0]) return 1;
        } else if (taken[0] == taken[1] && goals[0] != goals[1]) {
            return goals[0] > goals[1] ? 0 : 1;
        }
        return -1;
    }
}
