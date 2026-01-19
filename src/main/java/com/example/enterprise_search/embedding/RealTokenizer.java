package com.example.enterprise_search.embedding;

import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.LongBuffer;
import java.nio.file.*;
import java.util.*;

@Component
public class RealTokenizer {

    private static final int MAX_LENGTH = 128;
    private HuggingFaceTokenizer tokenizer;

    @PostConstruct
    public void init() {
        try {
            tokenizer = HuggingFaceTokenizer.newInstance(
                    extractToTempFile("models/tokenizer.json")
            );
        } catch (Exception e) {
            throw new RuntimeException("Tokenizer initialization failed", e);
        }
    }

    public Map<String, OnnxTensor> tokenize(
            OrtEnvironment env,
            String text
    ) throws Exception {

        Encoding encoding = tokenizer.encode(text);

        long[] inputIds = pad(encoding.getIds());
        long[] attentionMask = pad(encoding.getAttentionMask());
        long[] tokenTypeIds = pad(encoding.getTypeIds());

        Map<String, OnnxTensor> inputs = new HashMap<>();

        inputs.put("input_ids", tensor(env, inputIds));
        inputs.put("attention_mask", tensor(env, attentionMask));
        inputs.put("token_type_ids", tensor(env, tokenTypeIds));

        return inputs;
    }

    private long[] pad(long[] arr) {
        long[] padded = new long[MAX_LENGTH];
        Arrays.fill(padded, 0);
        System.arraycopy(arr, 0, padded, 0, Math.min(arr.length, MAX_LENGTH));
        return padded;
    }

    private OnnxTensor tensor(OrtEnvironment env, long[] data) throws Exception {
        return OnnxTensor.createTensor(
                env,
                LongBuffer.wrap(data),
                new long[]{1, data.length}
        );
    }

    private Path extractToTempFile(String resourcePath) throws Exception {
        InputStream is =
                getClass().getClassLoader().getResourceAsStream(resourcePath);

        if (is == null) {
            throw new RuntimeException("Resource not found: " + resourcePath);
        }

        Path tempFile = Files.createTempFile("tokenizer", ".json");
        Files.copy(is, tempFile, StandardCopyOption.REPLACE_EXISTING);
        tempFile.toFile().deleteOnExit();

        return tempFile;
    }
}

