package com.example.semantic_search.embedding;

import ai.djl.Model;
import ai.djl.inference.Predictor;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class EmbeddingService {

    private final ModelLoader modelLoader;
    private Predictor<String, float[]> predictor;

    public EmbeddingService(ModelLoader modelLoader) {
        this.modelLoader = modelLoader;
    }

    @PostConstruct
    public void init() {
        Model model = modelLoader.getModel();
        predictor = model.newPredictor(
                new MiniLMTranslator(modelLoader)
        );
        System.out.println("EmbeddingService initialized");
    }

    public float[] embed(String text) {
        try {
            float[] embedding = predictor.predict(text);

            // DEBUG LOGS (VERY IMPORTANT)
            System.out.println("<===EMBEDDING DEBUG===>");
            System.out.println("Text = " + text);
            System.out.println("Vector size = " + embedding.length);
            System.out.println("First 8 values = " +
                    Arrays.toString(Arrays.copyOfRange(embedding, 0, 8)));

            return embedding;

        } catch (Exception e) {
            throw new RuntimeException("Embedding generation failed", e);
        }
    }
}