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

public class MainActivity extends AppCompatActivity {

    FingerPaintView fpv1, fpv2;
    Paint p;

    private TextView FirstNumber, SecondNumber, tvOperator, tvResult;

    private Button btnClear, btnCalculate;
    private Button btnAdd, btnSubtract, btnMultiply, btnDivide;

    private MnistClassifier classifier;

   
    private int digit1;
    private int digit2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fpv1 = findViewById(R.id.fpv1);
        fpv2 = findViewById(R.id.fpv2);

        FirstNumber = findViewById(R.id.FirstNumber);
        SecondNumber = findViewById(R.id.SecondNumber);
        tvOperator = findViewById(R.id.Operator);
        tvResult = findViewById(R.id.Result);

        btnClear = findViewById(R.id.btnClear);
        btnCalculate = findViewById(R.id.btnCalculate);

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

        // Load the ML model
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

            FirstNumber.setText("First number:");
            SecondNumber.setText("Second number:");
            tvOperator.setText("");
            tvResult.setText("Result:");
        });

        //  buttons on click listeners
        btnAdd.setOnClickListener(v -> tvOperator.setText("+"));
        btnSubtract.setOnClickListener(v -> tvOperator.setText("-"));
        btnMultiply.setOnClickListener(v -> tvOperator.setText("×"));
        btnDivide.setOnClickListener(v -> tvOperator.setText("÷"));
    }

    // Thise method will generally be used to recognize if there are two numbers on the canvas
    private int recognizeTwoDigitNumber(FingerPaintView view) {

        Bitmap fullBitmap = view.exportToBitmap(
                view.getWidth(), view.getHeight()
        );

        
        int middle = fullBitmap.getWidth() / 2;

        Bitmap leftBitmap = Bitmap.createBitmap(fullBitmap, 0, 0,
                middle, fullBitmap.getHeight()
        );

        Bitmap rightBitmap = Bitmap.createBitmap(fullBitmap, middle, 0,
                fullBitmap.getWidth() - middle, fullBitmap.getHeight()
        );

        // Resize each half to 28x28 for the MNIST model
        Bitmap leftDigit = Bitmap.createScaledBitmap(
                leftBitmap, 28, 28, true
        );

        Bitmap rightDigit = Bitmap.createScaledBitmap(
                rightBitmap, 28, 28, true
        );

        // Make sure both halves contain a drawing
        if (!hasDrawing(leftDigit) || !hasDrawing(rightDigit)) {
            throw new IllegalArgumentException(
                    "Draw both digits in each box."
            );
        }

        // Recognize each individual digit
        int tens = classifier.doInference(leftDigit);
        int ones = classifier.doInference(rightDigit);

        // Combine the digits into one two-digit number
        int number = tens * 10 + ones;

        return number;
    }

    // This is kind of necessary because when we split the canvas into 2 halves for two digit recognition, it'll check if one half is empty. 
    private boolean hasDrawing(Bitmap bitmap) {

        int[] pixels = new int[28 * 28];

        bitmap.getPixels(
                pixels, 0, 28, 0, 0, 28, 28
        );

        int count = 0;

        for (int pixel : pixels) {
            if (Color.red(pixel) < 240) {
                count++;
            }
        }

        return count > 5;
    }

    // The method for recognizing numbers/digits
    private boolean recognizeDigits() {
        try {
            digit1 = recognizeTwoDigitNumber(fpv1);
            digit2 = recognizeTwoDigitNumber(fpv2);

            FirstNumber.setText("First number: " + digit1);
            SecondNumber.setText("Second number: " + digit2);

            return true;

        } catch (Exception e) {

            Toast.makeText(this, "Recognition error: ",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    // Perform the calculation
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
                        Toast.LENGTH_SHORT ).show();
                return;
            }
            result = (double) digit1 / digit2;
            
        } else {
            Toast.makeText(this, "Select an operator", 
                    Toast.LENGTH_SHORT).show();
            return;
        }

        tvResult.setText("Result: " + result);
    }
}

