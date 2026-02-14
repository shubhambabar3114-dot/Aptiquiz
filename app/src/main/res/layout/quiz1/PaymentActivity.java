package com.bob.quiz1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    private static final int UPI_PAYMENT = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        Button payButton = findViewById(R.id.pay_button);

        payButton.setOnClickListener(v -> {
            String amount = "1.00"; // Example amount
            String upiId = "your-upi-id@oksbi"; // Your UPI ID
            String name = "Your Name";
            String note = "Payment for PYQ Category";

            Uri uri = new Uri.Builder()
                    .scheme("upi")
                    .authority("pay")
                    .appendQueryParameter("pa", upiId)
                    .appendQueryParameter("pn", name)
                    .appendQueryParameter("tn", note)
                    .appendQueryParameter("am", amount)
                    .appendQueryParameter("cu", "INR")
                    .build();

            Intent upiPayIntent = new Intent(Intent.ACTION_VIEW);
            upiPayIntent.setData(uri);

            Intent chooser = Intent.createChooser(upiPayIntent, "Pay with");

            if (chooser.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(chooser, UPI_PAYMENT);
            } else {
                Toast.makeText(this, "No UPI app found, please install one to continue", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == UPI_PAYMENT) {
            if (resultCode == RESULT_OK || resultCode == 11) { // 11 for some UPI apps
                if (data != null) {
                    String trxt = data.getStringExtra("response");
                    if (trxt != null) {
                        // Simplified success check
                        if (trxt.toLowerCase().contains("success")) {
                            SharedPreferences prefs = getSharedPreferences("quiz_prefs", Context.MODE_PRIVATE);
                            prefs.edit().putBoolean("is_paid", true).apply();
                            Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show();
                            finish(); // Close the payment activity
                        } else {
                            Toast.makeText(this, "Payment failed.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Payment failed.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Payment failed.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Payment failed.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
