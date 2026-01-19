package com.example.enterprise_search.test;

import com.example.enterprise_search.service.EmbeddingService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmbeddingTestRunner {

    private final EmbeddingService embeddingService;

    public EmbeddingTestRunner(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @PostConstruct
    public void test() {
        List<Float> vec = embeddingService.embed("Reset password issue");
        System.out.println("Embedding size = " + vec.size());
    }
}

