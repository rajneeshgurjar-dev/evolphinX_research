package com.example.enterprise_search.service;

import com.example.enterprise_search.entity.*;
import com.example.enterprise_search.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class IndexingService {

    private final EmbeddingService embeddingService;
    private final QdrantVectorService qdrantVectorService;

    private final FaqRepository faqRepository;
    private final ProductDocRepository productDocRepository;
    private final SupportTicketRepository supportTicketRepository;
    private final PolicyRepository policyRepository;

    // FAQ

    public FaqEntity indexFaq(FaqEntity faq) {

        FaqEntity saved = faqRepository.save(faq);

        indexVectorSafe(
                faq.getQuestion() + " " + faq.getAnswer(),
                "faqs",
                saved.getId(),
                "question_answer"
        );

        return saved;
    }

    // PRODUCT DOC

    public ProductDocEntity indexProductDoc(ProductDocEntity doc) {

        ProductDocEntity saved = productDocRepository.save(doc);

        indexVectorSafe(
                saved.getOverview(),
                "product_docs",
                saved.getId(),
                "overview"
        );

        indexVectorSafe(
                saved.getUsageGuide(),
                "product_docs",
                saved.getId(),
                "usageGuide"
        );

        indexVectorSafe(
                saved.getLimitations(),
                "product_docs",
                saved.getId(),
                "limitations"
        );

        return saved;
    }

    // SUPPORT TICKET

    public SupportTicketEntity indexTicket(SupportTicketEntity ticket) {

        SupportTicketEntity saved = supportTicketRepository.save(ticket);

        indexVectorSafe(
                saved.getIssue(),
                "support_tickets",
                saved.getId(),
                "issue"
        );

        return saved;
    }

    // POLICY

    public PolicyEntity indexPolicy(PolicyEntity policy) {

        PolicyEntity saved = policyRepository.save(policy);

        indexVectorSafe(
                saved.getContent(),
                "policies",
                saved.getId(),
                "content"
        );

        return saved;
    }

    // CORE VECTOR LOGIC
    private void indexVectorSafe(
            String text,
            String mongoCollection,
            String mongoId,
            String field
    ) {
        if (text == null || text.isBlank()) {
            log.debug("Skipping empty text for {}:{}:{}", mongoCollection, mongoId, field);
            return;
        }

        try {
            List<Float> embedding = embeddingService.embed(text);

            qdrantVectorService.insertVector(
                    embedding,
                    mongoCollection,
                    mongoId,
                    field
            );

            log.info("Vector indexed in Qdrant | {}:{}:{}",
                    mongoCollection, mongoId, field);

        } catch (Exception ex) {
            // EVENTUAL CONSISTENCY STRATEGY
            log.error(
                    "Qdrant indexing FAILED | {}:{}:{} | Mongo data preserved",
                    mongoCollection, mongoId, field, ex
            );
        }
    }
}
