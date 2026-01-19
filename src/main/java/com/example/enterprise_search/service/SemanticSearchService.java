package com.example.enterprise_search.service;

import com.example.enterprise_search.dto.QdrantSearchResult;
import com.example.enterprise_search.dto.SemanticSearchRequest;
import com.example.enterprise_search.dto.SemanticSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SemanticSearchService {

    private final EmbeddingService embeddingService;
    private final QdrantSearchService qdrantSearchService;
    private final PointerResolutionService pointerResolutionService;

    public List<SemanticSearchResponse> search(SemanticSearchRequest request) {

        List<Float> queryEmbedding =
                embeddingService.embed(request.getQuery());

        List<QdrantSearchResult> hits =
                qdrantSearchService.search(
                        queryEmbedding,
                        request.getDomain(),
                        request.getTopK()
                );

        return hits.stream().map(hit -> {

            String text =
                    pointerResolutionService.resolve(
                            hit.getMongoCollection(),
                            hit.getMongoId(),
                            hit.getField()
                    );

            return SemanticSearchResponse.builder()
                    .collection(hit.getMongoCollection())
                    .documentId(hit.getMongoId())
                    .field(hit.getField())
                    .score(hit.getScore())
                    .matchedText(text)
                    .build();

        }).toList();
    }
}
