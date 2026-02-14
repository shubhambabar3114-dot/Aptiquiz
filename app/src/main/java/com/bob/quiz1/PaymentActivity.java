package com.bob.quiz1;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    private ActivityResultLauncher<Intent> upiPaymentLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        upiPaymentLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK || result.getResultCode() == 11) {
                        Intent data = result.getData();
                        if (data != null) {
                            String trxt = data.getStringExtra("response");
                            if (trxt != null) {
                                if (trxt.toLowerCase().contains("success")) {
                                    SharedPreferences prefs = getSharedPreferences("quiz_prefs", Context.MODE_PRIVATE);
                                    prefs.edit().putBoolean("is_paid", true).apply();
                                    Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show();
                                    finish();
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
                });

        Button payButton = findViewById(R.id.pay_button);

        payButton.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("quiz_prefs", MODE_PRIVATE);
            String userName = prefs.getString("user_name", "Quiz1 User");

            String amount = "1.00";
            String upiId = "shubhambabar3114@okhdfcbank";
            String note = "Payment for PYQ Category";
            String transactionRefId = "TID" + System.currentTimeMillis();

            Uri uri = new Uri.Builder()
                    .scheme("upi")
                    .authority("pay")
                    .appendQueryParameter("pa", upiId)
                    .appendQueryParameter("pn", userName)
                    .appendQueryParameter("tn", note)
                    .appendQueryParameter("am", amount)
                    .appendQueryParameter("cu", "INR")
                    .appendQueryParameter("tr", transactionRefId) // Adding a unique transaction reference
                    .build();

            Intent upiPayIntent = new Intent(Intent.ACTION_VIEW);
            upiPayIntent.setData(uri);

            Intent chooser = Intent.createChooser(upiPayIntent, "Pay with");

            if (upiPayIntent.resolveActivity(getPackageManager()) != null) {
                upiPaymentLauncher.launch(chooser);
            } else {
                Toast.makeText(this, "No UPI app found, please install one to continue", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
