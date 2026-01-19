package com.example.semantic_search.service;

import com.example.semantic_search.domain.Faq;
import com.example.semantic_search.embedding.EmbeddingService;
import com.example.semantic_search.repository.FaqRepository;
import com.example.semantic_search.vector.QdrantService;
import org.springframework.stereotype.Service;

@Service
public class FaqService {

    private final FaqRepository faqRepository;
    private final EmbeddingService embeddingService;
    private final QdrantService qdrantService;

    public FaqService(FaqRepository faqRepository,
                      EmbeddingService embeddingService,
                      QdrantService qdrantService) {
        this.faqRepository = faqRepository;
        this.embeddingService = embeddingService;
        this.qdrantService = qdrantService;
    }

    public Faq saveFaq(String question, String answer) {

        //Save in MongoDB
        Faq faq = faqRepository.save(new Faq(question, answer));

        //Generate embedding
        float[] embedding = embeddingService.embed(question+" "+answer);

        //Upsert into Qdrant
        qdrantService.upsertVector(
                embedding,
                faq.getId(),
                "faqs",
                "question"
        );

        return faq;
    }
}
