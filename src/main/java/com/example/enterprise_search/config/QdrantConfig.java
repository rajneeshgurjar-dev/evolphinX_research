package com.example.enterprise_search.config;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class QdrantConfig {

    @Bean
    public QdrantClient qdrantClient() {

        // gRPC connection to Qdrant (NO REST)
        return new QdrantClient(
                QdrantGrpcClient.newBuilder(
                        "localhost",
                        6334,
                        false   // false = no TLS (local docker)
                ).build()
        );
    }
}
