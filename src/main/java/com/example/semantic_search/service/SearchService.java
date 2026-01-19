package com.example.semantic_search.service;

import com.example.semantic_search.domain.DocumentEntity;
import com.example.semantic_search.dto.SearchResponse;
import com.example.semantic_search.embedding.EmbeddingService;
import com.example.semantic_search.repository.DocumentRepository;
import com.example.semantic_search.repository.FaqRepository;
import com.example.semantic_search.vector.QdrantService;
import io.qdrant.client.grpc.JsonWithInt;
import io.qdrant.client.grpc.Points.ScoredPoint;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SearchService {

    private final EmbeddingService embeddingService;
    private final QdrantService qdrantService;
    private final FaqRepository faqRepository;
    private final DocumentRepository documentRepository;

    public SearchService(
            EmbeddingService embeddingService,
            QdrantService qdrantService,
            FaqRepository faqRepository,
            DocumentRepository documentRepository
    ) {
        this.embeddingService = embeddingService;
        this.qdrantService = qdrantService;
        this.faqRepository = faqRepository;
        this.documentRepository = documentRepository;
    }

    public List<SearchResponse> search(String query, int limit) {

        // Query embedding
        float[] queryEmbedding = embeddingService.embed(query);
        System.out.println("Query embedding size = " + queryEmbedding.length);

        // Vector search in Qdrant
        List<ScoredPoint> points =
                qdrantService.search(queryEmbedding, limit);

        List<SearchResponse> responses = new ArrayList<>();

        for (ScoredPoint point : points) {

            Map<String, JsonWithInt.Value> payload = point.getPayloadMap();

            if (payload == null
                    || !payload.containsKey("mongo_id")
                    || !payload.containsKey("collection")
                    || !payload.containsKey("field")) {
                continue;
            }

            String mongoId = payload.get("mongo_id").getStringValue();
            String source  = payload.get("collection").getStringValue();
            String field   = payload.get("field").getStringValue();

            double score = point.getScore();

            if ("faqs".equals(source)) {

                faqRepository.findById(new ObjectId(mongoId))
                        .ifPresent(faq ->
                                responses.add(
                                        new SearchResponse(
                                                "faqs",
                                                "question",
                                                faq.getQuestion(),
                                                score
                                        )
                                )
                        );

            } else if ("documents".equals(source)) {

                documentRepository.findById(new ObjectId(mongoId))
                        .ifPresent(doc -> {

                            String text = extractField(doc, field);

                            responses.add(
                                    new SearchResponse(
                                            "documents",
                                            field,
                                            text,
                                            score
                                    )
                            );
                        });
            }
        }

        return responses;
    }

    private String extractField(DocumentEntity doc, String field) {

        return switch (field) {
            case "title" -> doc.getTitle();
            case "summary" -> doc.getSummary();
            case "content" -> doc.getContent();
            default -> "";
        };
    }
}
