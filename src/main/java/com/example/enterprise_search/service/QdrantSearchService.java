package com.example.enterprise_search.service;

import com.example.enterprise_search.dto.QdrantSearchResult;
import com.example.enterprise_search.grpc.VectorGrpcClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QdrantSearchService {

    private final VectorGrpcClient grpcClient;

    public List<QdrantSearchResult> search(
            List<Float> embedding,
            String domain,
            int topK
    ) {

        try {
            var response =
                    grpcClient.searchAsync(embedding, domain, topK)
                            .get(); // wait safely (NOT gRPC blocking)

            return response.getHitsList().stream()
                    .map(hit -> new QdrantSearchResult(
                            hit.getMongoCollection(),
                            hit.getMongoId(),
                            hit.getField(),
                            hit.getScore()
                    ))
                    .toList();

        } catch (Exception e) {
            throw new RuntimeException("gRPC search failed", e);
        }
    }
}
