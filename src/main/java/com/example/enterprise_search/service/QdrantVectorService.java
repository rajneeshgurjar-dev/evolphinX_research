package com.example.enterprise_search.service;

import com.example.enterprise_search.grpc.VectorGrpcClient;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QdrantVectorService {

    private final VectorGrpcClient grpcClient;

    @Async
    public void insertVector(
            List<Float> embedding,
            String mongoCollection,
            String mongoId,
            String field
    ) {

        System.out.println(">>> Async thread started for vector indexing");

        try {
            grpcClient.insertVector(
                    embedding,
                    mongoCollection,
                    mongoId,
                    field
            );

            System.out.println(">>> Vector indexing completed");

        } catch (Exception ex) {
            System.err.println("Vector indexing failed: " + ex.getMessage());
        }
    }
}
