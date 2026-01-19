package com.example.semantic_search.vector;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.VectorParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class QdrantCollectionManager {

    private final QdrantClient qdrantClient;

    @Value("${qdrant.collection}")
    private String collectionName;

    @Value("${qdrant.vector.size}")
    private int vectorSize;

    public QdrantCollectionManager(QdrantClient qdrantClient) {
        this.qdrantClient = qdrantClient;
    }

    @PostConstruct
    public void init() {
        System.out.println("🚀 Initializing Qdrant collection...");
        initOrUpdateCollection();
    }

    private void initOrUpdateCollection() {
        try {
            boolean exists = qdrantClient
                    .collectionExistsAsync(collectionName)
                    .get();

            if (!exists) {
                createCollection();
            }

            // 🔥 FORCE INDEXING (SDK CORRECT WAY)
            qdrantClient.updateCollectionAsync(
                    Collections.UpdateCollection.newBuilder()
                            .setCollectionName(collectionName)
                            .setOptimizersConfig(
                                    Collections.OptimizersConfigDiff.newBuilder()
                                            .setIndexingThreshold(1)
                                            .build()
                            )
                            .build()
            ).get();

            System.out.println("✅ Optimizer config updated (indexing_threshold=1)");

        } catch (Exception e) {
            throw new RuntimeException("Failed to init/update Qdrant collection", e);
        }
    }

    private void createCollection() throws Exception {

        VectorParams vectorParams = VectorParams.newBuilder()
                .setSize(vectorSize)
                .setDistance(Distance.Cosine)
                .build();

        qdrantClient
                .createCollectionAsync(collectionName, vectorParams)
                .get();

        System.out.println("✅ Qdrant collection created: " + collectionName);
    }
}
