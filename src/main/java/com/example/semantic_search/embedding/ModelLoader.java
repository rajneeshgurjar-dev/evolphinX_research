package com.example.semantic_search.embedding;

import ai.djl.Model;
import ai.djl.engine.Engine;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.djl.Device;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.nio.file.Paths;

@Component
public class ModelLoader {

    private Model model;
    private HuggingFaceTokenizer tokenizer;

    @PostConstruct
    public void load() throws Exception {

        // DJL 0.25.x – correct API
        Engine engine = Engine.getInstance(); // NO arguments
        model = engine.newModel("minilm", Device.cpu()); // Device mandatory

        // Load ONNX model directory
        model.load(Paths.get("src/main/resources/model"), "model");

        tokenizer = HuggingFaceTokenizer.newInstance(
                Paths.get("src/main/resources/model/tokenizer.json")
        );

        System.out.println("MiniLM model loaded successfully");
    }

    public Model getModel() {
        return model;
    }

    public HuggingFaceTokenizer getTokenizer() {
        return tokenizer;
    }
}
