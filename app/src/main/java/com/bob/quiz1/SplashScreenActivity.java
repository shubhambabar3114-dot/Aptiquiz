package com.bob.quiz1;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class SplashScreenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusBarColor();
        setContentView(R.layout.activity_splash_screen);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
            boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

            startActivity(new Intent(this, isLoggedIn ? MainActivity.class : LoginActivity.class));
            finish();
        }, 2000);
    }

    @SuppressWarnings("deprecation")
    private void setStatusBarColor() {
        Window window = getWindow();
        // window.setStatusBarColor is deprecated in API 35 (Android 15)
        // We suppress the warning because we still want to set a specific color
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.colorPrimary));

        new WindowInsetsControllerCompat(window, window.getDecorView())
                .setAppearanceLightStatusBars(true);
    }
}
