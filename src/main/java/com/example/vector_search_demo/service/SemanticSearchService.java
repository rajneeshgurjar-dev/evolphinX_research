package com.example.vector_search_demo.service;

import com.example.vector_search_demo.dto.SearchResultDto;

import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class SemanticSearchService {

    private final MongoTemplate mongoTemplate;
    private final EmbeddingService embeddingService;

    public List<SearchResultDto> search(
            String query,
            int topK,
            String domain,
            String category
    ) {

        List<Float> queryVector = embeddingService.embed(query);
        System.out.println("------------------------------");
        System.out.println(queryVector);
        System.out.println("------------------------------");
        Document vectorSearch = new Document("$vectorSearch",
                new Document("index", "embedding_index")
                        .append("path", "embedding")
                        .append("queryVector", queryVector)
                        .append("numCandidates", topK * 10)
                        .append("limit", topK)
        );

        List<Document> pipeline = new ArrayList<>();
        pipeline.add(vectorSearch);

        if (domain != null) {
            pipeline.add(new Document("$match",
                    new Document("domain", domain)));
        }

        if (category != null) {
            pipeline.add(new Document("$match",
                    new Document("category", category)));
        }

        pipeline.add(new Document("$project",
                new Document("text", 1)
                        .append("domain", 1)
                        .append("category", 1)
                        .append("score",
                                new Document("$meta", "vectorSearchScore"))
        ));

        Aggregation aggregation =
                Aggregation.newAggregation(
                        pipeline.stream()
                                .map(d -> (AggregationOperation) context -> d)
                                .toList()
                );

        return mongoTemplate.aggregate(
                        aggregation,
                        "documents",
                        Document.class
                )
                .getMappedResults()
                .stream()
                .map(d -> new SearchResultDto(
                        d.getObjectId("_id").toHexString(),
                        d.getString("text"),
                        d.getDouble("score")
                ))
                .toList();
    }

}
