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

    private static final long SHOT_MS = 8000;
    private static final int[][] IMAGES = {
            {R.id.img_team1_score1, R.id.img_team1_score2, R.id.img_team1_score3, R.id.img_team1_score4, R.id.img_team1_score5},
            {R.id.img_team2_score1, R.id.img_team2_score2, R.id.img_team2_score3, R.id.img_team2_score4, R.id.img_team2_score5}
    };

    private final ShootoutState state = new ShootoutState();
    private String[][] players = new String[2][];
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

        for (int t = 0; t < 2; t++) {
            players[t] = getIntent().getStringArrayExtra("players" + t);
            keepers[t] = getIntent().getStringExtra("keeper" + t);
        }

        if (isTimed()) {
            time = findViewById(R.id.txt_time_display);
            startStop = findViewById(R.id.btn_start_stop);
            restart = findViewById(R.id.btn_restart);
            startStop.setOnClickListener(v -> {
                if (player < 0) choosePlayer();
                else if (running) pauseTimer();
                else startTimer();
            });
            restart.setOnClickListener(v -> resetTimer());
            // Lets the umpire record a shot that finished before 8 seconds
            time.setOnClickListener(v -> {
                if (!running && remaining < SHOT_MS) askResult();
            });
            resetTimer();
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

    private void choosePlayer() {
        int t = state.team;
        List<String> labels = new ArrayList<>();
        List<Integer> indexes = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            if (!state.used[t][i]) {
                labels.add("#" + players[t][i]);
                indexes.add(i);
            }
        }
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

    private void startTimer() {
        if (remaining <= 0) { askResult(); return; }
        running = true;
        startStop.setText("Stop Time");
        restart.setEnabled(false);
        timer = new CountDownTimer(remaining, 50) {
            @Override
            public void onTick(long ms) {
                remaining = ms;
                showTime();
            }
            @Override
            public void onFinish() {
                remaining = 0;
                pauseTimer();
                askResult();
            }
        }.start();
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        running = false;
        startStop.setText("Start Time");
        restart.setEnabled(true);
        showTime();
    }

    private void resetTimer() {
        remaining = SHOT_MS;
        pauseTimer();
    }

    private void showTime() {
        String text = String.format(Locale.getDefault(), "%.1f s", remaining / 1000.0);
        if (!running && remaining < SHOT_MS) text += "\n(tap to record)";
        time.setText(text);
    }

    private void askResult() {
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

    private void finishShot(boolean scored) {
        ImageView image = findViewById(IMAGES[state.team][state.taken[state.team] % 5]);
        image.setImageResource(scored ? R.drawable.check : R.drawable.cross);
        state.record(player, scored);
        player = -1;
        updateScore();
        if (isTimed()) resetTimer();

        int winner = state.winner();
        if (winner < 0) {
            choosePlayer();
            return;
        }
        findViewById(isTimed() ? R.id.btn_start_stop : R.id.btn_record).setEnabled(false);
        new AlertDialog.Builder(this)
                .setTitle("Team " + (winner + 1) + " wins!")
                .setMessage(state.goals[0] + " - " + state.goals[1])
                .setPositiveButton("View board", null)
                .setNegativeButton("Home", (d, w) -> goHome())
                .show();
    }

    private void updateScore() {
        boolean suddenDeath = state.taken[0] >= 5 && state.taken[1] >= 5 && state.winner() < 0;
        setText(R.id.text_score, "Score: " + state.goals[0] + " - " + state.goals[1]
                + (suddenDeath ? "\nSudden death" : ""));
    }

    private void clearImages() {
        for (int[] column : IMAGES) {
            for (int id : column) {
                ((ImageView) findViewById(id)).setImageResource(R.drawable.placeholder);
            }
        }
    }

    private void setText(int id, String text) {
        ((TextView) findViewById(id)).setText(text);
    }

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
