package com.example.semantic_search.config;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QdrantConfig {

    @Bean
    public QdrantGrpcClient qdrantGrpcClient() {
        return QdrantGrpcClient
                .newBuilder("localhost", 6334, false)
                .build();
    }

    @Bean
    public QdrantClient qdrantClientWrapper(QdrantGrpcClient grpcClient) {
        return new QdrantClient(grpcClient);
    }
}