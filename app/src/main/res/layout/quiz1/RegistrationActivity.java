package com.bob.quiz1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bob.quiz1.databinding.ActivityRegistrationBinding;

public class RegistrationActivity extends AppCompatActivity {

    private ActivityRegistrationBinding binding;
    private DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = new DbHelper(this);

        binding.btnRegister.setOnClickListener(v -> {
            String name = binding.etRegName.getText().toString().trim();
            String phone = binding.etRegPhone.getText().toString().trim();
            // Convert email to lowercase to ensure case-insensitive login
            String email = binding.etRegEmail.getText().toString().trim().toLowerCase();
            String password = binding.etRegPassword.getText().toString().trim();

            // Call the validation method
            if (validateInput(name, phone, email, password)) {
                
                // Save user data to SQLite database
                boolean isInserted = dbHelper.registerUser(name, phone, email, password);

                if (isInserted) {
                    Toast.makeText(RegistrationActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();

                    // Navigate to Login so the user can sign in with their new credentials
                    startActivity(new Intent(RegistrationActivity.this, LoginActivity.class));
                    finish();
                } else {
                    Toast.makeText(RegistrationActivity.this, "Registration failed! User may already exist.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(RegistrationActivity.this, LoginActivity.class));
            finish();
        });
    }

    private boolean validateInput(String name, String phone, String email, String password) {
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your name", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (phone.length() != 10 || !phone.matches("\\d+")) {
            Toast.makeText(this, "Phone number must be exactly 10 digits", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!email.endsWith("@gmail.com")) {
            Toast.makeText(this, "Email must be a valid @gmail.com address", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show();
            return false;
        }

        // All checks passed
        return true;
    }
}
