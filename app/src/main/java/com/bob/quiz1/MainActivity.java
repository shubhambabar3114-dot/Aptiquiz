package com.bob.quiz1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bob.quiz1.Adapters.CategoryAdapter;
import com.bob.quiz1.Models.CategoryModel;
import com.bob.quiz1.databinding.ActivityMainBinding;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;
    CategoryAdapter adapter;
    ArrayList<CategoryModel> list;
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageView menuIcon;
    View header;
    private DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        drawerLayout = binding.main;
        navigationView = binding.navigationView;
        header = navigationView.getHeaderView(0);
        menuIcon = binding.menuIcon;

        updateNavHeader();
        setupNavigation();
        setupBackPress();

        // --- Database Loading Logic ---
        binding.shimmerDialog.startShimmer();
        binding.shimmerDialog.setVisibility(View.VISIBLE);
        binding.rvCategory.setVisibility(View.GONE);

        try {
            dbHelper = new DbHelper(this);
            list = dbHelper.getAllCategories();
        } catch (Throwable e) {
            e.printStackTrace();
            Toast.makeText(this, "Database Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            list = new ArrayList<>();
        }

        // Add the permanent "PYQ" category
        list.add(new CategoryModel("PYQ", "https://i.ibb.co/2SRm1V9/pyq.png", "PYQ", "paid"));


        binding.shimmerDialog.stopShimmer();
        binding.shimmerDialog.setVisibility(View.GONE);

        if (list != null && !list.isEmpty()) {
            GridLayoutManager layoutManager = new GridLayoutManager(this, 2);
            binding.rvCategory.setLayoutManager(layoutManager);
            adapter = new CategoryAdapter(this, list);
            binding.rvCategory.setAdapter(adapter);
            binding.rvCategory.setVisibility(View.VISIBLE);
        } else {
            Toast.makeText(MainActivity.this, "No categories found in database.", Toast.LENGTH_LONG).show();
        }

        // --- Search Logic ---
        binding.searchEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (adapter != null) {
                    adapter.search(s.toString());
                }
            }
        });
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    // Minimize the app instead of finishing the activity.
                    // This prevents the black screen issue by sending the app to the background.
                    moveTaskToBack(true);
                }
            }
        });
    }

    private void setupNavigation() {
        // Disable default icon tinting to show original drawable colors
        navigationView.setItemIconTintList(null);

        menuIcon.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });

        navigationView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.share) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT, "Hye, I am Using best online quiz app: http://play.google.com/store/apps/details?id=" + getPackageName());
                startActivity(intent);
            } else if (itemId == R.id.rate) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName())));
            } else if (itemId == R.id.privacy) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("Add Privacy Policy Link")));
            } else if (itemId == R.id.history) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            }
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        binding.btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
            prefs.edit().clear().apply();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void updateNavHeader() {
        TextView tvUserName = header.findViewById(R.id.user_name);
        TextView tvUserEmail = header.findViewById(R.id.user_email);
        SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
        String userName = prefs.getString("user_name", "User Name");
        String userEmail = prefs.getString("user_email", "user@example.com");

        if (tvUserName != null) {
            tvUserName.setText(userName);
        }
        if (tvUserEmail != null) {
            tvUserEmail.setText(userEmail);
        }
    }
}
