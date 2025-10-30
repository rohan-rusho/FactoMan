package com.perahuarokkh.app;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.math.BigInteger;

public class MainActivity extends AppCompatActivity {

    private EditText inputNumberFactoMan;
    private CardView resultCard;
    private TextView textFactorialResult, textFactorialDigits, textFactorialSteps;
    private Button btnCalculate, btnCopy, btnShare, btnReset;

    // Safety limits (to avoid excessive memory/time and extremely long steps display)
    private static final int MAX_N = 2000;         // max allowed input
    private static final int FULL_STEPS_LIMIT = 50; // show full multiplication sequence only up to this n

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        inputNumberFactoMan = findViewById(R.id.inputNumberFactoMan);
        resultCard = findViewById(R.id.resultCardFactoMan);
        textFactorialResult = findViewById(R.id.textFactorialResult);
        textFactorialDigits = findViewById(R.id.textFactorialDigits);
        textFactorialSteps = findViewById(R.id.textFactorialSteps);
        btnCalculate = findViewById(R.id.btnCalculateFactoMan);
        btnCopy = findViewById(R.id.btnCopyFactoMan);
        btnShare = findViewById(R.id.btnShareFactoMan);
        btnReset = findViewById(R.id.btnResetFactoMan);

        btnCalculate.setOnClickListener(v -> calculateFactorial());

        btnReset.setOnClickListener(v -> {
            inputNumberFactoMan.setText("");
            resultCard.setVisibility(View.GONE);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        });

        btnCopy.setOnClickListener(v -> {
            String payload = buildShareText();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("FactoMan Result", payload);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(MainActivity.this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            String payload = buildShareText();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, payload);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }

    private void calculateFactorial() {
        String input = inputNumberFactoMan.getText().toString().trim();
        if (TextUtils.isEmpty(input)) {
            inputNumberFactoMan.setError("Please enter an integer");
            return;
        }

        int n;
        try {
            n = Integer.parseInt(input);
        } catch (NumberFormatException ex) {
            inputNumberFactoMan.setError("Invalid integer");
            return;
        }

        if (n < 0) {
            inputNumberFactoMan.setError("Enter a non-negative integer");
            return;
        }
        if (n > MAX_N) {
            inputNumberFactoMan.setError("Limit is " + MAX_N + " to avoid heavy computation");
            return;
        }

        long start = System.currentTimeMillis();
        BigInteger fact = BigInteger.ONE;
        StringBuilder stepsBuilder = new StringBuilder();

        if (n == 0 || n == 1) {
            fact = BigInteger.ONE;
            stepsBuilder.append("1 = 1");
        } else {
            // compute factorial iteratively and (optionally) build steps
            for (int i = 1; i <= n; i++) {
                fact = fact.multiply(BigInteger.valueOf(i));
            }

            if (n <= FULL_STEPS_LIMIT) {
                // show full multiplication sequence: 1 × 2 × ... × n = result
                for (int i = 1; i <= n; i++) {
                    if (i > 1) stepsBuilder.append(" × ");
                    stepsBuilder.append(i);
                }
                stepsBuilder.append(" = ").append(fact.toString());
            } else {
                // truncated steps: show the beginning and the end of the sequence
                int head = 20;
                int tail = 5;
                if (head + tail >= n) {
                    // unlikely, but fallback to show full
                    for (int i = 1; i <= n; i++) {
                        if (i > 1) stepsBuilder.append(" × ");
                        stepsBuilder.append(i);
                    }
                    stepsBuilder.append(" = ").append(fact.toString());
                } else {
                    for (int i = 1; i <= head; i++) {
                        if (i > 1) stepsBuilder.append(" × ");
                        stepsBuilder.append(i);
                    }
                    stepsBuilder.append(" × ... × ");
                    for (int i = n - tail + 1; i <= n; i++) {
                        if (i > n - tail + 1) stepsBuilder.append(" × ");
                        stepsBuilder.append(i);
                    }
                    stepsBuilder.append(" = (result has ").append(fact.toString().length()).append(" digits)");
                    stepsBuilder.append("\n\nFull result shown above 'Result' field; steps truncated for readability.");
                }
            }
        }

        long elapsed = System.currentTimeMillis() - start;

        // display
        textFactorialResult.setText("Result (" + n + "!): " + fact.toString());
        textFactorialDigits.setText("Digits: " + fact.toString().length() + " • computed in " + elapsed + " ms");
        textFactorialSteps.setText(stepsBuilder.toString());

        resultCard.setVisibility(View.VISIBLE);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private String buildShareText() {
        StringBuilder sb = new StringBuilder();
        sb.append(textFactorialResult.getText().toString()).append("\n");
        sb.append(textFactorialDigits.getText().toString()).append("\n\n");
        sb.append("Steps:\n").append(textFactorialSteps.getText().toString());
        return sb.toString();
    }
}