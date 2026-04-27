package com.example.petpalsapp;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.AbstractMap;
import java.util.Map;
import java.util.PriorityQueue;

public class AnimalDetector {

    private static final int INPUT_SIZE = 224;
    private static final int NUM_CLASSES = 1001;
    private static final String MODEL_FILE = "mobilenet_v1_1.0_224_quant.tflite";

    private Interpreter tflite;
    private Context context;


    public AnimalDetector(Context context) throws IOException {
        this.context = context;
        tflite = new Interpreter(loadModelFile());
    }


    public boolean isAnimal(Uri imageUri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                    context.getContentResolver(), imageUri);

            Bitmap resized = Bitmap.createScaledBitmap(
                    bitmap, INPUT_SIZE, INPUT_SIZE, true);

            ByteBuffer inputBuffer = ByteBuffer.allocateDirect(
                    INPUT_SIZE * INPUT_SIZE * 3);
            inputBuffer.order(ByteOrder.nativeOrder());

            int[] pixels = new int[INPUT_SIZE * INPUT_SIZE];
            resized.getPixels(pixels, 0, INPUT_SIZE, 0, 0,
                    INPUT_SIZE, INPUT_SIZE);

            for (int pixel : pixels) {
                inputBuffer.put((byte) ((pixel >> 16) & 0xFF));
                inputBuffer.put((byte) ((pixel >> 8) & 0xFF));
                inputBuffer.put((byte) (pixel & 0xFF));
            }

            byte[][] output = new byte[1][NUM_CLASSES];
            tflite.run(inputBuffer, output);

            // TOP-5 logic
            PriorityQueue<Map.Entry<Integer, Float>> topK =
                    new PriorityQueue<>((a, b) ->
                            Float.compare(a.getValue(), b.getValue()));

            for (int i = 0; i < NUM_CLASSES; i++) {
                float prob = (output[0][i] & 0xFF) / 255.0f;
                topK.add(new AbstractMap.SimpleEntry<>(i, prob));
                if (topK.size() > 5) topK.poll();
            }

            //  If ANY top-5 is animal  TRUE
            for (Map.Entry<Integer, Float> entry : topK) {
                if (entry.getKey() >= 1 &&
                        entry.getKey() <= 397 &&
                        entry.getValue() > 0.1f) {
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Model loader
    private MappedByteBuffer loadModelFile() throws IOException {
        AssetFileDescriptor fileDescriptor =
                context.getAssets().openFd(MODEL_FILE);
        FileInputStream inputStream =
                new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel channel = inputStream.getChannel();
        return channel.map(FileChannel.MapMode.READ_ONLY,
                fileDescriptor.getStartOffset(),
                fileDescriptor.getDeclaredLength());
    }

    //  Close interpreter
    public void close() {
        if (tflite != null) tflite.close();
    }
}