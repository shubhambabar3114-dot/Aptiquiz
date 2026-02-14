package com.bob.quiz1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class LauncherActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        Intent intent;
        if (isLoggedIn) {
            // User is logged in, go to MainActivity
            intent = new Intent(this, MainActivity.class);
        } else {
            // User is not logged in, go to LoginActivity
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        finish(); // Finish this activity so user can't navigate back to it
    }
}
