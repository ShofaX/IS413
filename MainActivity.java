package com.example.is413project;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.nex3z.fingerpaintview.FingerPaintView;
import androidx.appcompat.app.AppCompatDelegate;
import android.content.res.Configuration;

public class MainActivity extends AppCompatActivity {

    FingerPaintView fpv1, fpv2;
    Paint p;

    private TextView FirstNumber, SecondNumber, tvOperator, tvResult, tvHistory;

    private Button btnClear, btnCalculate, btnDarkMode;
    private Button btnAdd, btnSubtract, btnMultiply, btnDivide;

    private MnistClassifier classifier;

    private int digit1;
    private int digit2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // setting up the findviewbyids

        fpv1 = findViewById(R.id.fpv1);
        fpv2 = findViewById(R.id.fpv2);

        FirstNumber = findViewById(R.id.FirstNumber);
        SecondNumber = findViewById(R.id.SecondNumber);
        tvOperator = findViewById(R.id.Operator);
        tvResult = findViewById(R.id.Result);
        tvHistory = findViewById(R.id.tvHistory);


        btnClear = findViewById(R.id.btnClear);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnDarkMode = findViewById(R.id.btnDarkMode);

        btnAdd = findViewById(R.id.btnAdd);
        btnSubtract = findViewById(R.id.btnSubtract);
        btnMultiply = findViewById(R.id.btnMultiply);
        btnDivide = findViewById(R.id.btnDivide);

        // Set up drawing
        p = new Paint();
        p.setStyle(Paint.Style.STROKE);
        p.setColor(Color.BLACK);
        p.setStrokeWidth(28);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);

        fpv1.setPen(p);
        fpv2.setPen(p);

        // Load the ML model (we put the machine learning model stuff in MnistClassiver.java)
        classifier = new MnistClassifier(this);

        // Calculate button
        btnCalculate.setText("Calculate");

        btnCalculate.setOnClickListener(v -> {
            if (recognizeDigits()) {
                calculate();
            }
        });

        // Clear button
        btnClear.setOnClickListener(v -> {
            fpv1.clear();
            fpv2.clear();

            digit1 = 0;
            digit2 = 0;

            FirstNumber.setText("First digit:");
            SecondNumber.setText("Second digit:");
            tvOperator.setText("");
            tvResult.setText("Result:");
        });

        // Operator buttons for plus, subtract, etc
        btnAdd.setOnClickListener(v -> tvOperator.setText("+"));
        btnSubtract.setOnClickListener(v -> tvOperator.setText("-"));
        btnMultiply.setOnClickListener(v -> tvOperator.setText("×"));
        btnDivide.setOnClickListener(v -> tvOperator.setText("÷"));



// Dark Mode implementation below: Checks theme, sets button text name
        int currentNightMode = getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;

        if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            btnDarkMode.setText("Light Mode");
        } else {
            btnDarkMode.setText("Dark Mode");
        }

// Switches between light and dark mode
        btnDarkMode.setOnClickListener(v -> {
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {

                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES);
            }
        });
    }

    // This method is used for digit recognition, where we utilize exporttobitmap and inference.
    private boolean recognizeDigits() {

        try {

            // 28x28
            Bitmap bitmap1 = fpv1.exportToBitmap(28, 28);
            Bitmap bitmap2 = fpv2.exportToBitmap(28, 28);

            // Recognize each digit
            digit1 = classifier.doInference(bitmap1);
            FirstNumber.setText("First number: " + digit1);


            digit2 = classifier.doInference(bitmap2);
            SecondNumber.setText("Second number: " + digit2);

            // Display recognized digits

            SecondNumber.setText("Second number: " + digit2);

            return true;

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Recognition error: " + e.getMessage(),
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }
    }

    // Calculator method
    private void calculate() {

        double result = 0;

        String operator = tvOperator.getText().toString();

        if (operator.equals("+")) {
            result = digit1 + digit2;

        } else if (operator.equals("-")) {
            result = digit1 - digit2;

        } else if (operator.equals("×")) {
            result = digit1 * digit2;

        } else if (operator.equals("÷")) {
            if (digit2 == 0) {
                Toast.makeText(this, "Can't divide by zero",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            result = (double) digit1 / digit2;
        } else {

            Toast.makeText(this, "Select an operator please",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        tvResult.setText("Result: " + result);

        tvHistory.append("\n" + digit1 + " " + operator + " " + digit2 + " = " + result);
    }
}
