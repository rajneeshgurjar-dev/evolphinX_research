package com.example.vector_search_demo.service;

import com.example.vector_search_demo.entity.TextDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TextDocumentService {

    private final MongoTemplate mongoTemplate;
    private final EmbeddingService embeddingService;

    public TextDocument save(String text, String domain, String category) {

        List<Float> embedding = embeddingService.embed(text);

        TextDocument doc = TextDocument.builder()
                .text(text)
                .embedding(embedding)
                .domain(domain)
                .category(category)
                .build();

        return mongoTemplate.insert(doc);
    }
}
