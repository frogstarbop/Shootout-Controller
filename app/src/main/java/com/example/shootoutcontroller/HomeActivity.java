package com.example.shootoutcontroller;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.ui.AppBarConfiguration;
import android.net.Uri;

import com.example.shootoutcontroller.databinding.ActivityHomeBinding;

import android.view.Menu;
import android.view.MenuItem;

public class HomeActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());

        ActivityHomeBinding binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.btn_start_with_timing).setOnClickListener(v -> openEditTeams(true));
        findViewById(R.id.btn_start_without_timing).setOnClickListener(v -> openEditTeams(false));
        findViewById(R.id.btn_licenses).setOnClickListener(v ->
                startActivity(new Intent(this, LicensesActivity.class)));
        findViewById(R.id.btn_source_code).setOnClickListener(v ->
                {
                   String url = "https://github.com/frogstarbop/Shootout-Controller";
                   Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                   startActivity(intent);
                });
    }

    /*
     * Open the edit teams page
     * @param timed: whether the button selected was the timed one
     */
    private void openEditTeams(boolean timed) {
        Intent intent = new Intent(this, EditTeams.class);
        intent.putExtra("timed", timed);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}