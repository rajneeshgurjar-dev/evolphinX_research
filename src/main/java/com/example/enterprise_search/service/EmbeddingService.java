package com.example.enterprise_search.service;

import ai.onnxruntime.*;

import com.example.enterprise_search.embedding.RealTokenizer;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

@Service
public class EmbeddingService {

    private static final int EMBEDDING_DIM = 384;

    private OrtEnvironment env;
    private OrtSession session;

    private final RealTokenizer tokenizer;

    public EmbeddingService(RealTokenizer tokenizer) {
        this.tokenizer = tokenizer;
    }

    @PostConstruct
    public void init() {
        try {
            env = OrtEnvironment.getEnvironment();

            InputStream modelStream =
                    getClass().getClassLoader().getResourceAsStream("models/model.onnx");

            session = env.createSession(modelStream.readAllBytes());

        } catch (Exception e) {
            throw new RuntimeException("EmbeddingService init failed", e);
        }
    }

    public List<Float> embed(String text) {
        try {
            Map<String, OnnxTensor> inputs =
                    tokenizer.tokenize(env, text);

            OrtSession.Result result = session.run(inputs);
            float[][][] output =
                    (float[][][]) result.get(0).getValue();

            // Mean pooling → sentence vector
            float[] sentenceEmbedding = meanPool(output[0]);

            return normalize(sentenceEmbedding);

        } catch (Exception e) {
            throw new RuntimeException("Embedding generation failed", e);
        }
    }

    private float[] meanPool(float[][] tokenEmbeddings) {

        int tokens = tokenEmbeddings.length;
        int dim = tokenEmbeddings[0].length;

        float[] pooled = new float[dim];

        for (float[] token : tokenEmbeddings) {
            for (int i = 0; i < dim; i++) {
                pooled[i] += token[i];
            }
        }

        for (int i = 0; i < dim; i++) {
            pooled[i] /= tokens;
        }

        return pooled;
    }

    private List<Float> normalize(float[] vector) {
        double norm = 0.0;
        for (float v : vector) norm += v * v;
        norm = Math.sqrt(norm);

        List<Float> result = new ArrayList<>(EMBEDDING_DIM);
        for (float v : vector) {
            result.add((float) (v / norm));
        }
        return result;
    }
}
