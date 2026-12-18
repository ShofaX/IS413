package com.example.is413project;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import org.tensorflow.lite.Interpreter;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class MnistClassifier {

    private Interpreter interpreter;
    private Context context;

    public MnistClassifier(Context context) {
        this.context = context;
        try { // interpreter for the file
            interpreter = new Interpreter(loadModelFile());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public int doInference(Bitmap bitmap) {
        // 28 * 28 gave null, probably too small of a buffer, went with 4 * 28 * 28
        ByteBuffer input = ByteBuffer.allocateDirect(4 * 28 * 28);
        input.order(ByteOrder.nativeOrder());

        int[] pixels = new int[28 * 28];
        bitmap.getPixels(pixels, 0, 28, 0, 0, 28, 28);

        // Used for converting the pixels into numbers, checks for black/white pixels
        for (int i = 0; i < pixels.length; i++) {
            if (pixels[i] == -1) {
                input.putFloat(0);
            } else {
                input.putFloat(1);
            }
        }

        float[][] output = new float[1][10];   // 10 classes, so float [1][10]

        input.rewind (); // moves bytebuffer position so tensflow can read the input pixels from start
        interpreter.run(input, output);

        // determines what digit is recognized
        int digit = 0;
        for (int i = 1; i < 10; i++) {
            if (output[0][i] > output[0][digit]) {
                digit = i;
            }
        }
        return digit;
    }

    // MappedByteBuffer for mnist
    private MappedByteBuffer loadModelFile() throws IOException {
        AssetFileDescriptor assetFileDescriptor =
                context.getAssets().openFd("digit.tflite");
        FileInputStream fileInputStream =
                new FileInputStream(assetFileDescriptor.getFileDescriptor());
        FileChannel fileChannel = fileInputStream.getChannel();
        long startOffset = assetFileDescriptor.getStartOffset();
        long length = assetFileDescriptor.getLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, length);
    }
}
