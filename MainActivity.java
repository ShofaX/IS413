package com.example.is413project;


import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.nex3z.fingerpaintview.FingerPaintView;
import android.graphics.Bitmap;

public class MainActivity extends AppCompatActivity {

    FingerPaintView fpv1, fpv2;
    Paint p;
    private TextView FirstNumber, SecondNumber, tvOperator, tvResult;
    private Button btnClear, btnCalculate, btnAdd, btnSubtract, btnMultiply, btnDivide; ;
    private MnistClassifier classifier;
    private double digit1;
    private double digit2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // fpv views
        fpv1 = findViewById(R.id.fpv1);
        fpv2 = findViewById(R.id.fpv2);

        // TextViews
        FirstNumber = findViewById(R.id.FirstNumber);
        SecondNumber = findViewById(R.id.SecondNumber);
        tvOperator = findViewById(R.id.Operator);
        tvResult = findViewById(R.id.Result);

        // Buttons
        btnClear = findViewById(R.id.btnClear);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnAdd = findViewById(R.id.btnAdd);
        btnSubtract = findViewById(R.id.btnSubtract);
        btnMultiply = findViewById(R.id.btnMultiply);
        btnDivide = findViewById(R.id.btnDivide);

        // fpv set up
        p = new Paint();
        p.setStyle(Paint.Style.STROKE);
        p.setColor(Color.BLACK);
        p.setStrokeWidth(28);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);

        fpv1.setPen(p);
        fpv2.setPen(p);

        // Loads MnistClassifier
        classifier = new MnistClassifier(this);

        // calc button
        btnCalculate.setText("Calculate");
        btnCalculate.setOnClickListener(v -> { recognizeDigits();
            calculate();
        });

        // Clears drawings
        btnClear.setOnClickListener(v -> {
            fpv1.clear();
            fpv2.clear();

            FirstNumber.setText("First digit:");
            SecondNumber.setText("Second digit:");
        });

        btnAdd.setOnClickListener(v -> tvOperator.setText("+"));
        btnSubtract.setOnClickListener(v -> tvOperator.setText("-"));
        btnMultiply.setOnClickListener(v -> tvOperator.setText("×"));
        btnDivide.setOnClickListener(v -> tvOperator.setText("÷"));

    }

    private void recognizeDigits() {
        // This method is used for recognizing digits, utilizing bitmap and the mnistclassifier.

        try {

            // Converts the drawings to 28x28 via exporttobitmap
            Bitmap bitmap1 = fpv1.exportToBitmap(28, 28);
            Bitmap bitmap2 = fpv2.exportToBitmap(28, 28);

            // MNIST recognition on the digits
            digit1 = classifier.doInference(bitmap1);
            digit2 = classifier.doInference(bitmap2);

            FirstNumber.setText("First digit: " + digit1);
            SecondNumber.setText("Second digit: " + digit2);

        } catch (Exception e) {

            Toast.makeText(this,
                    "Recognition error", Toast.LENGTH_SHORT).show();

        }
    }

    private void calculate() {
        // Calculate method used for calculating the recognized digits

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
                Toast.makeText(this, "Cannot divide by zero",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            result = digit1 / digit2;

        } else {
            Toast.makeText(this, "Select an operator",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        tvResult.setText("Result: " + result);
    }
}

