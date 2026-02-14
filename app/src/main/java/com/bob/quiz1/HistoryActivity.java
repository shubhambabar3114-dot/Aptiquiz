package com.bob.quiz1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bob.quiz1.Adapters.HistoryAdapter;
import com.bob.quiz1.Models.HistoryModel;
import com.bob.quiz1.databinding.ActivityHistoryBinding;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ActivityHistoryBinding binding;
    HistoryAdapter adapter;
    ArrayList<HistoryModel> list;
    DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DbHelper(this);
        
        // Get the current logged-in user email
        SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
        String userEmail = prefs.getString("user_email", "guest@example.com");

        list = dbHelper.getRecentHistory(userEmail);

        if (list.isEmpty()) {
            binding.rvHistory.setVisibility(View.GONE);
            binding.tvNoHistory.setVisibility(View.VISIBLE);
        } else {
            binding.rvHistory.setVisibility(View.VISIBLE);
            binding.tvNoHistory.setVisibility(View.GONE);
            
            binding.rvHistory.setLayoutManager(new LinearLayoutManager(this));
            adapter = new HistoryAdapter(list);
            binding.rvHistory.setAdapter(adapter);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
