package com.example.resqher;

import android.content.Context;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.MappedByteBuffer;

public class GenderClassifier {
    private Interpreter interpreter;

    public GenderClassifier(Context context) throws IOException {
        interpreter = new Interpreter(loadModelFile(context, "gender_classifier.tflite"));
    }

    private MappedByteBuffer loadModelFile(Context context, String modelFile) throws IOException {
        File file = new File(context.getFilesDir(), modelFile);
        FileInputStream fis = new FileInputStream(file);
        FileChannel fileChannel = fis.getChannel();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, 0, fileChannel.size());
    }

    public boolean isFemale(TensorImage inputImage) {
        // Prepare the input tensor
        TensorBuffer outputBuffer = TensorBuffer.createFixedSize(new int[]{1, 2}, org.tensorflow.lite.DataType.FLOAT32);
        interpreter.run(inputImage.getBuffer(), outputBuffer.getBuffer());

        // Get output probabilities
        float[] results = outputBuffer.getFloatArray();
        float femaleProbability = results[1]; // Assuming index 1 represents "female"

        return femaleProbability > 0.5; // Threshold for classification
    }
}
