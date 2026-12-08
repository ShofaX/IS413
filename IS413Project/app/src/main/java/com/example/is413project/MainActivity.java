package com.example.is413project;


import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.nex3z.fingerpaintview.FingerPaintView;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import android.content.res.AssetFileDescriptor;



public class MainActivity extends AppCompatActivity {
    FingerPaintView fpv1, fpv2;
    Paint p;
    private TextView FirstNumber, SecondNumber, tvOperator, tvResult;
    private Button btnAdd, btnSubtract, btnMultiply, btnDivide, btnClear, btnCalculate;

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

        btnAdd = findViewById(R.id.btnAdd);
        btnSubtract = findViewById(R.id.btnSubtract);
        btnMultiply = findViewById(R.id.btnMultiply);
        btnDivide = findViewById(R.id.btnDivide);
        btnClear = findViewById(R.id.btnClear);
        btnCalculate = findViewById(R.id.btnCalculate);


        p = new Paint();
        p.setStyle(Paint.Style.STROKE);
        p.setColor(Color.BLACK);
        p.setStrokeWidth(28);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        fpv1.setPen(p);
        fpv2.setPen(p);

        btnAdd.setOnClickListener(v -> tvOperator.setText("+"));
        btnSubtract.setOnClickListener(v -> tvOperator.setText("-"));
        btnMultiply.setOnClickListener(v -> tvOperator.setText("×"));
        btnDivide.setOnClickListener(v -> tvOperator.setText("÷"));
        btnClear.setOnClickListener(v -> {
            fpv1.clear();
            fpv2.clear();
            tvResult.setText("Result:");
        });

        // Placeholder for MNIST recognition and calculation
        btnCalculate.setOnClickListener(v ->
                Toast.makeText(this, "",
                        Toast.LENGTH_SHORT).show());

        // We still need to implement mappedbytebuffer, MNIST, bitmap, etc

    }
}

