package com.example.semantic_search.vector;

import com.example.semantic_search.common.constants.VectorConstants;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.JsonWithInt.Value;
import io.qdrant.client.grpc.Points.*;

import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class QdrantService {

    private final QdrantClient qdrantClient;
    private final QdrantGrpcClient grpcClient;

    @org.springframework.beans.factory.annotation.Value("${qdrant.collection}")
    private String collectionName;

    public QdrantService(QdrantClient qdrantClient,
                         QdrantGrpcClient grpcClient) {
        this.qdrantClient = qdrantClient;
        this.grpcClient = grpcClient;
    }

    // UPSERT VECTOR
    public void upsertVector(
            float[] embedding,
            ObjectId mongoId,
            String sourceCollection,
            String sourceField
    ) {

        float[] normalized = normalize(embedding);
        List<Float> vector = toFloatList(normalized);

        PointStruct point = PointStruct.newBuilder()
                .setId(
                        PointId.newBuilder()
                                .setUuid(UUID.randomUUID().toString())
                                .build()
                )
                .setVectors(
                        Vectors.newBuilder()
                                .setVector(
                                        Vector.newBuilder()
                                                .addAllData(vector)
                                                .build()
                                )
                                .build()
                )
                .putPayload(
                        VectorConstants.PAYLOAD_MONGO_ID,
                        Value.newBuilder().setStringValue(mongoId.toHexString()).build()
                )
                .putPayload(
                        VectorConstants.PAYLOAD_COLLECTION,
                        Value.newBuilder().setStringValue(sourceCollection).build()
                )
                .putPayload(
                        VectorConstants.PAYLOAD_FIELD,
                        Value.newBuilder().setStringValue(sourceField).build()
                )
                .build();

        try {
            qdrantClient
                    .upsertAsync(
                            UpsertPoints.newBuilder()
                                    .setCollectionName(collectionName)
                                    .addPoints(point)
                                    .build()
                    )
                    .get();

            System.out.println("VECTOR UPSERTED & SEARCHABLE");

        } catch (Exception e) {
            throw new RuntimeException("Qdrant upsert failed", e);
        }
    }


    //SEMANTIC SEARCH
    public List<ScoredPoint> search(float[] queryEmbedding, int limit) {

        if (queryEmbedding == null || queryEmbedding.length == 0) {
            throw new IllegalArgumentException("Query embedding is empty");
        }

        float[] normalized = normalize(queryEmbedding);
        List<Float> vector = toFloatList(normalized);

        SearchPoints request = SearchPoints.newBuilder()
                .setCollectionName(collectionName)
                .addAllVector(vector)
                .setLimit(limit)
                .setWithPayload(
                        WithPayloadSelector.newBuilder()
                                .setEnable(true)
                                .build()
                )
                .build();

        try {
            List<ScoredPoint> results = qdrantClient
                    .searchAsync(request)
                    .get();

            System.out.println("Search returned " + results.size() + " results");
            return results;

        } catch (Exception e) {
            throw new RuntimeException("Qdrant search failed: " + e.getMessage(), e);
        }
    }






    // UTIL
    private List<Float> toFloatList(float[] array) {
        List<Float> list = new ArrayList<>(array.length);
        for (float v : array) {
            list.add(v);
        }
        return list;
    }

    private float[] normalize(float[] vector) {
        double norm = 0.0;
        for (float v : vector) {
            norm += v * v;
        }

        if (norm == 0.0) {
            return vector; // safety fallback
        }

        norm = Math.sqrt(norm);

        float[] normalized = new float[vector.length];
        for (int i = 0; i < vector.length; i++) {
            normalized[i] = (float) (vector[i] / norm);
        }
        return normalized;
    }
}
