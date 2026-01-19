package com.example.semantic_search.embedding.test;

import com.example.semantic_search.embedding.EmbeddingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("embedding-test") // 👈 optional but BEST
public class EmbeddingTestRunner implements CommandLineRunner {

    private final EmbeddingService embeddingService;

    public EmbeddingTestRunner(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @Override
    public void run(String... args) {

        System.out.println("🔹 Starting Embedding Test...");

        float[] embedding = embeddingService.embed(
                "This is a semantic search embedding test"
        );

        System.out.println("✅ Embedding generated successfully");
        System.out.println("➡ Embedding dimension = " + embedding.length);

        // Optional: print first 5 values
        System.out.print("➡ Sample values: ");
        for (int i = 0; i < 5; i++) {
            System.out.print(embedding[i] + " ");
        }
        System.out.println();
    }
}
