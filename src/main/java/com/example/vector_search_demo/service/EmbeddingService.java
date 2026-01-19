package com.example.vector_search_demo.service;


import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {

    private static final int EMBEDDING_DIM = 384;

    private static final OrtEnvironment env;
    private static final OrtSession session;

    static {
        try {
            env = OrtEnvironment.getEnvironment();

            InputStream modelStream =
                    EmbeddingService.class
                            .getClassLoader()
                            .getResourceAsStream("models/all-MiniLM-L6-v2.onnx");

            byte[] modelBytes = modelStream.readAllBytes();

            session = env.createSession(
                    modelBytes,
                    new OrtSession.SessionOptions()
            );

        } catch (Exception e) {
            throw new RuntimeException("Failed to load ONNX model", e);
        }
    }

    public List<Float> embed(String text) {
        try {
            Map<String, OnnxTensor> inputs =
                    RealTokenizer.tokenize(env, text);

            OrtSession.Result result = session.run(inputs);

            // Output: [1, seq_len, 384]
            float[][][] tokenEmbeddings =
                    (float[][][]) result.get(0).getValue();

            int seqLen = tokenEmbeddings[0].length;
            float[] pooled = new float[EMBEDDING_DIM];

            // Mean Pooling
            for (int t = 0; t < seqLen; t++) {
                for (int i = 0; i < EMBEDDING_DIM; i++) {
                    pooled[i] += tokenEmbeddings[0][t][i];
                }
            }

            for (int i = 0; i < EMBEDDING_DIM; i++) {
                pooled[i] /= seqLen;
            }

            List<Float> embedding = new ArrayList<>();
            for (float v : pooled) {
                embedding.add(v);
            }

            return embedding;

        } catch (Exception e) {
            throw new RuntimeException("Embedding generation failed", e);
        }
    }
}
