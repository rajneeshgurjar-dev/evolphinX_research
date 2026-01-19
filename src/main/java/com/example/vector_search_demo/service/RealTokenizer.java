package com.example.vector_search_demo.service;

import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;

import java.nio.LongBuffer;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class RealTokenizer {

    private static final int MAX_LENGTH = 128;
    private static final HuggingFaceTokenizer tokenizer;

    static {
        try {
            Path tokenizerPath = Paths.get(
                    RealTokenizer.class
                            .getClassLoader()
                            .getResource("models/tokenizer.json")
                            .toURI()
            );

            tokenizer = HuggingFaceTokenizer.newInstance(tokenizerPath);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load HuggingFace tokenizer", e);
        }
    }

    public static Map<String, OnnxTensor> tokenize(
            OrtEnvironment env,
            String text
    ) throws Exception {

        Encoding encoding = tokenizer.encode(text);

        long[] inputIds = padOrTruncate(encoding.getIds());
        long[] attentionMask = padOrTruncate(encoding.getAttentionMask());
        long[] tokenTypeIds = padOrTruncate(encoding.getTypeIds());

        Map<String, OnnxTensor> inputs = new HashMap<>();

        inputs.put(
                "input_ids",
                OnnxTensor.createTensor(
                        env,
                        LongBuffer.wrap(inputIds),
                        new long[]{1, MAX_LENGTH}
                )
        );

        inputs.put(
                "attention_mask",
                OnnxTensor.createTensor(
                        env,
                        LongBuffer.wrap(attentionMask),
                        new long[]{1, MAX_LENGTH}
                )
        );

        inputs.put(
                "token_type_ids",
                OnnxTensor.createTensor(
                        env,
                        LongBuffer.wrap(tokenTypeIds),
                        new long[]{1, MAX_LENGTH}
                )
        );

        return inputs;
    }

    private static long[] padOrTruncate(long[] original) {
        long[] result = new long[MAX_LENGTH];

        int len = Math.min(original.length, MAX_LENGTH);
        System.arraycopy(original, 0, result, 0, len);

        return result;
    }
}
