package com.cizgifilmtvapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPinDigits, editTextAttempts;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPinStrengthResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPinDigits = findViewById(R.id.editTextPinDigits);
        editTextAttempts = findViewById(R.id.editTextAttempts);
        btnCalculate = findViewById(R.id.btnCalculatePinStrength);
        btnCopy = findViewById(R.id.btnCopyPinStrength);
        btnShare = findViewById(R.id.btnSharePinStrength);
        btnReset = findViewById(R.id.btnResetPinStrength);
        resultCard = findViewById(R.id.resultCardPinStrength);
        textPinStrengthResult = findViewById(R.id.textPinStrengthResult);

        resultCard.setVisibility(View.VISIBLE);
        textPinStrengthResult.setText("Strength score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePinStrength();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculatePinStrength() {
        String digitsStr = editTextPinDigits.getText().toString().trim();
        String attemptsStr = editTextAttempts.getText().toString().trim();

        if (digitsStr.isEmpty() || attemptsStr.isEmpty()) {
            Toast.makeText(this, "Enter PIN digits and attempts.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int digits = Integer.parseInt(digitsStr);
            int attempts = Integer.parseInt(attemptsStr);

            if (digits <= 0 || attempts <= 0) {
                resultText = "Digits and attempts must be greater than zero.";
            } else {
                // Total combinations: 10^digits
                double totalComb = Math.pow(10, digits);
                double successProbability = Math.min(1.0, attempts / totalComb);
                int score;
                if (successProbability < 0.01) score = 5;
                else if (successProbability < 0.05) score = 4;
                else if (successProbability < 0.1) score = 3;
                else if (successProbability < 0.2) score = 2;
                else score = 1;
                resultText = "Strength Score: " + score + " / 5";
            }
            textPinStrengthResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textPinStrengthResult.setText("Strength score will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PinStrength Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextPinDigits.setText("");
        editTextAttempts.setText("");
        resultText = "";
        textPinStrengthResult.setText("Strength score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}