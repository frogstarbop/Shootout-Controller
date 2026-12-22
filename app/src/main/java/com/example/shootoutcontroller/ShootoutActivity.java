package com.example.shootoutcontroller;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ShootoutActivity extends AppCompatActivity {

    //8 Seconds - length of a shootout
    private static final long SHOT_MS = 8000;
    //2d list of the image fields, list of the team 1 fields first, then the team 2 fields
    private static final int[][] IMAGES = {
            {R.id.img_team1_score1, R.id.img_team1_score2, R.id.img_team1_score3, R.id.img_team1_score4, R.id.img_team1_score5},
            {R.id.img_team2_score1, R.id.img_team2_score2, R.id.img_team2_score3, R.id.img_team2_score4, R.id.img_team2_score5}
    };

    private static final int[][] NUMBERS = {
            {R.id.txt_team1_score1, R.id.txt_team1_score2, R.id.txt_team1_score3, R.id.txt_team1_score4, R.id.txt_team1_score5},
            {R.id.txt_team2_score1, R.id.txt_team2_score2, R.id.txt_team2_score3, R.id.txt_team2_score4, R.id.txt_team2_score5}
    };

    //Singleton of the shootout state
    private final ShootoutState state = new ShootoutState();
    //list of players, separated 2d like the image fields
    private String[][] players = new String[2][];
    //Keepers (only two, no need for 2d)
    private String[] keepers = new String[2];
    private int player = -1; // -1 until a shot taker is chosen

    private CountDownTimer timer;
    private long remaining = SHOT_MS;
    private boolean running;
    private Button startStop, restart;
    private TextView time;

    protected int layoutId() { return R.layout.activity_shootout; }
    protected boolean isTimed() { return true; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(layoutId());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        //Get the players and keepers from the passed intents from the previous editteam pages
        for (int t = 0; t < 2; t++) {
            players[t] = getIntent().getStringArrayExtra("players" + t);
            keepers[t] = getIntent().getStringExtra("keeper" + t);
        }

        //if this is a timed window......
        if (isTimed()) {
            //Find the necessary elements on the layout
            time = findViewById(R.id.txt_time_display);
            startStop = findViewById(R.id.btn_start_stop);
            restart = findViewById(R.id.btn_restart);
            //Set the click of the startstop button, if a player hasn't bee chosen then activate choose player, else if its running then pause the time, otherwise start the time
            startStop.setOnClickListener(v -> {
                if (player < 0) choosePlayer();
                else if (running) pauseTimer();
                else startTimer();
            });
            //Set the restart button listener to reset the timer
            restart.setOnClickListener(v -> resetTimer());
            // Lets the umpire record a shot that finished before 8 seconds
            time.setOnClickListener(v -> {
                if (!running && remaining < SHOT_MS) askResult();
            });
            resetTimer();
            //If it isnt timed then just choose a player or ask the result
        } else {
            findViewById(R.id.btn_record).setOnClickListener(v -> {
                if (player < 0) choosePlayer();
                else askResult();
            });
        }

        findViewById(R.id.imageButton).setOnClickListener(v -> confirmExit());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() { confirmExit(); }
        });

        updateScore();
        choosePlayer();
    }

    /*
     Choose the player for the shot
     */
    private void choosePlayer() {
        //Get the current team
        int t = state.team;
        //Initialize a set of labels and indexes
        List<String> labels = new ArrayList<>();
        List<Integer> indexes = new ArrayList<>();
        //Populate the sets of labels and indexes
        for (int i = 0; i < 5; i++) {
            if (!state.used[t][i]) {
                labels.add("#" + players[t][i]);
                indexes.add(i);
            }
        }
        //Create a dialog that appears to select a player
        new AlertDialog.Builder(this)
                .setTitle("Team " + (t + 1) + ": who is taking the shot?")
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    player = indexes.get(which);
                    // Starting a new set of five: clear the board
                    if (state.taken[0] == state.taken[1] && state.taken[0] > 0 && state.taken[0] % 5 == 0) {
                        clearImages();
                    }
                    String keeper = keepers[1 - t];
                    setText(R.id.txt_current_team, "Current team: Team " + (t + 1));
                    setText(R.id.txt_current_player, "Current player: #" + players[t][player]
                            + (keeper.isEmpty() ? "" : " (GK #" + keeper + ")"));
                })
                .setCancelable(false)
                .setNeutralButton("Exit", (d, w) -> finish())
                .show();
    }

    /*
     Start the timer
     */
    private void startTimer() {
        //If the timer is complete then ask the result and return
        if (remaining <= 0) { askResult(); return; }
        running = true;
        startStop.setText("Stop Time");
        restart.setEnabled(false);
        //Create the Countdown timer, decrement by 50ms
        timer = new CountDownTimer(remaining, 50) {
            //Display time every tick
            @Override
            public void onTick(long ms) {
                remaining = ms;
                showTime();
            }
            //When finish, pause the timer and ask for the result
            @Override
            public void onFinish() {
                remaining = 0;
                pauseTimer();
                askResult();
            }
        }.start();
    }

    /*
     Pause the timer
     */
    private void pauseTimer() {
        //If the timer exists then cancel the timer
        if (timer != null) timer.cancel();
        running = false;
        startStop.setText("Start Time");
        restart.setEnabled(true);
        showTime();
    }

    /*
     reset the timer back to the initial 8 seconds
     */
    private void resetTimer() {
        remaining = SHOT_MS;
        pauseTimer();
    }

    /*
     display the current time
     */
    private void showTime() {
        //Format to 1dp
        String text = String.format(Locale.getDefault(), "%.1f s", remaining / 1000.0);
        //If it isnt running but theres time remaining (i.e. paused) then record the result
        if (!running && remaining < SHOT_MS) text += "\n(tap to record)";
        //Set the time text to the formatted text above
        time.setText(text);
    }

    /*
     Ask for the result of a shot
     */
    private void askResult() {
        //Build a dialog to select a result
        new AlertDialog.Builder(this)
                .setTitle("Shot result")
                .setItems(new String[]{"Successful", "Missed", "Retake"}, (d, which) -> {
                    if (which == 2) {
                        if (isTimed()) resetTimer();
                    } else {
                        finishShot(which == 0);
                    }
                })
                .setCancelable(false)
                .show();
    }

    /*
     Finish a shot
     */
    private void finishShot(boolean scored) {
        //Find the appropriate imageview for the current shot
        int slot = state.taken[state.team] % 5;
        setText(NUMBERS[state.team][slot], "#" + players[state.team][player]);
        ImageView image = findViewById(IMAGES[state.team][slot]);
        //Set the image resource to the appropriate result
        image.setImageResource(scored ? R.drawable.check : R.drawable.cross);
        //Record to the state the player and the result
        state.record(player, scored);
        //Reset the player selected status
        player = -1;
        updateScore();
        //If this is a timed shootout then reset the timer
        if (isTimed()) resetTimer();

        //Check for a winner
        int winner = state.winner();
        //If there is no winner, then go again to the next shot
        if (winner < 0) {
            choosePlayer();
            return;
        }
        //If there is a winner, display
        findViewById(isTimed() ? R.id.btn_start_stop : R.id.btn_record).setEnabled(false);
        new AlertDialog.Builder(this)
                .setTitle("Team " + (winner + 1) + " wins!")
                .setMessage(state.goals[0] + " - " + state.goals[1])
                .setPositiveButton("View board", null)
                .setNegativeButton("Home", (d, w) -> goHome())
                .show();
    }

    /*
     Update the score
     */
    private void updateScore() {
        //check if it is sudden death and adjust if necessary
        boolean suddenDeath = state.taken[0] >= 5 && state.taken[1] >= 5 && state.winner() < 0;
        setText(R.id.text_score, "Score: " + state.goals[0] + " - " + state.goals[1]
                + (suddenDeath ? "\nSudden death" : ""));
    }

    /*
     Clear the images (used when resetting or when going past 5 shots)
     */
    private void clearImages() {
        for (int[] column : IMAGES) {
            for (int id : column) {
                ((ImageView) findViewById(id)).setImageResource(R.drawable.placeholder);
            }
        }
        for (int[] column : NUMBERS) {
            for (int id : column) setText(id, "");
        }
    }

    /*
     Set the text of a particular textview
     */
    private void setText(int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }

    /*
     Check whether the user intends to leave the shootout
     */
    private void confirmExit() {
        if (state.winner() >= 0) { goHome(); return; }
        new AlertDialog.Builder(this)
                .setTitle("Abandon this shootout?")
                .setPositiveButton("Abandon", (d, w) -> goHome())
                .setNegativeButton("Keep going", null)
                .show();
    }

    private void goHome() {
        startActivity(new Intent(this, HomeActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (running) pauseTimer();
    }
}