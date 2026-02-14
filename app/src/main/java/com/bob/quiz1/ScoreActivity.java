package com.bob.quiz1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.bob.quiz1.databinding.ActivityScoreBinding;

import java.util.concurrent.TimeUnit;

public class ScoreActivity extends AppCompatActivity {

    ActivityScoreBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScoreBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // --- Get Data from Intent ---
        int totalQuestions = getIntent().getIntExtra("total_questions", 0);
        int correctAnswers = getIntent().getIntExtra("correct", 0);
        int wrongAnswers = getIntent().getIntExtra("wrong", 0);
        long timeTaken = getIntent().getLongExtra("time_taken", 0);
        boolean cheatingDetected = getIntent().getBooleanExtra("cheating_detected", false);

        // --- Calculate and Display Results ---
        int skippedQuestions = totalQuestions - (correctAnswers + wrongAnswers);

        binding.totalQuestions.setText(String.valueOf(totalQuestions));
        binding.correct.setText(String.valueOf(correctAnswers));
        binding.wrong.setText(String.valueOf(wrongAnswers));
        binding.skip.setText(String.valueOf(skippedQuestions));
        binding.score.setText(String.valueOf(correctAnswers));

        String timeFormatted = String.format("%02d:%02d min",
                TimeUnit.MILLISECONDS.toMinutes(timeTaken),
                TimeUnit.MILLISECONDS.toSeconds(timeTaken) - TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(timeTaken))
        );
        binding.time.setText(timeFormatted);

        // --- Handle Cheating Message ---
        if (cheatingDetected) {
            binding.violationMessage.setVisibility(View.VISIBLE);
        }

        // --- Button Click Listeners ---
        binding.reAttempt.setOnClickListener(v -> {
            Intent intent = new Intent(ScoreActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        binding.exit.setOnClickListener(v -> {
            Intent intent = new Intent(ScoreActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}
