package com.example.shootoutcontroller;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashSet;
import java.util.Set;

public class EditTeams extends AppCompatActivity {

    private static final int[] FIELDS = {R.id.player1_number, R.id.player2_number,
            R.id.player3_number, R.id.player4_number, R.id.player5_number};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_edit_teams);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        //Get the current team from the intent that was passed through
        int team = getIntent().getIntExtra("team", 0);

        //Find the title view and set it to the appropriate team number
        ((TextView) findViewById(R.id.txt_edit_title)).setText("Edit Team " + (team + 1));

        //Set all of the fields to numerical inputs only
        for (int id : FIELDS) ((EditText) findViewById(id)).setInputType(InputType.TYPE_CLASS_NUMBER);
        ((EditText) findViewById(R.id.gk_number)).setInputType(InputType.TYPE_CLASS_NUMBER);

        //Set the on click listeners to finish and next respectively
        findViewById(R.id.imageButton).setOnClickListener(v -> finish());
        findViewById(R.id.btn_edit_team_next).setOnClickListener(v -> next(team));
    }

    private void next(int team) {
        String[] numbers = new String[5];
        //the set of numbers that have already been used
        Set<String> seen = new HashSet<>();

        //For all players...
        for (int i = 0; i < 5; i++) {
            //Find the appropriate player field
            EditText field = findViewById(FIELDS[i]);
            //Get the inputted text and trim leading and trailing whitespace
            numbers[i] = field.getText().toString().trim();
            //If it is empty or the number has already been used then...
            if (numbers[i].isEmpty() || !seen.add(numbers[i])) {
                //If its empty then prompt for a number, otherwise inform the user that the number is a duplicate
                field.setError(numbers[i].isEmpty() ? "Required" : "Number already used");
                //Focus the field
                field.requestFocus();
                return;
            }
        }
        //Get the keeper's number
        EditText gk = findViewById(R.id.gk_number);
        String keeper = gk.getText().toString().trim();

        //If the user selected the timed button previously. then the target is the timed activity, otherwise the target is untimed
        boolean timed = getIntent().getBooleanExtra("timed", true);
        //If we are on the first runthrough of the team, then go to the next team, otherwise go to the appropriate shootout timed/untimed page
        Class<?> target = team == 0 ? EditTeams.class
                : timed ? ShootoutActivity.class : ShootoutNoTimerActivity.class;

        //Create a new intent and pass the team number, name, players, and keeper for the current team
        Intent intent = new Intent(this, target);
        intent.putExtras(getIntent()); // carries Team 1 and the timing choice forward
        intent.putExtra("team", 1);
        String name = ((EditText) findViewById(R.id.team_name)).getText().toString().trim();
        intent.putExtra("name" + team, name.isEmpty() ? "Team " + (team + 1) : name);
        intent.putExtra("players" + team, numbers);
        intent.putExtra("keeper" + team, keeper);
        //After both teams have been entered, let the umpire choose who takes the first shot
        if (team == 1) {
            String name0 = intent.getStringExtra("name0");
            String name1 = intent.getStringExtra("name1");
            new AlertDialog.Builder(this)
                    .setTitle("Which team starts?")
                    .setItems(new String[]{name0, name1}, (dialog, which) -> {
                        intent.putExtra("startingTeam", which);
                        startActivity(intent);
                    })
                    .setCancelable(false)
                    .show();
        } else {
            //Start the next team page
            startActivity(intent);
        }
    }
}
