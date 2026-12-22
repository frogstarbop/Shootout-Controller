package com.example.shootoutcontroller;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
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

        int team = getIntent().getIntExtra("team", 0);
        ((TextView) findViewById(R.id.txt_edit_title)).setText("Edit Team " + (team + 1));
        for (int id : FIELDS) ((EditText) findViewById(id)).setInputType(InputType.TYPE_CLASS_NUMBER);
        ((EditText) findViewById(R.id.gk_number)).setInputType(InputType.TYPE_CLASS_NUMBER);

        findViewById(R.id.imageButton).setOnClickListener(v -> finish());
        findViewById(R.id.btn_edit_team_next).setOnClickListener(v -> next(team));
    }

    private void next(int team) {
        String[] numbers = new String[5];
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            EditText field = findViewById(FIELDS[i]);
            numbers[i] = field.getText().toString().trim();
            if (numbers[i].isEmpty() || !seen.add(numbers[i])) {
                field.setError(numbers[i].isEmpty() ? "Required" : "Number already used");
                field.requestFocus();
                return;
            }
        }
        EditText gk = findViewById(R.id.gk_number);
        String keeper = gk.getText().toString().trim();

        boolean timed = getIntent().getBooleanExtra("timed", true);
        Class<?> target = team == 0 ? EditTeams.class
                : timed ? ShootoutActivity.class : ShootoutNoTimerActivity.class;
        Intent intent = new Intent(this, target);
        intent.putExtras(getIntent()); // carries Team 1 and the timing choice forward
        intent.putExtra("team", 1);
        intent.putExtra("players" + team, numbers);
        intent.putExtra("keeper" + team, keeper);
        startActivity(intent);
    }
}
