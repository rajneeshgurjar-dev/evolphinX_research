package com.example.enterprise_search.service;

import com.example.enterprise_search.entity.*;
import com.example.enterprise_search.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PointerResolutionService {

    private final FaqRepository faqRepository;
    private final ProductDocRepository productDocRepository;
    private final SupportTicketRepository supportTicketRepository;
    private final PolicyRepository policyRepository;

    public String resolve(String collection, String mongoId, String field) {

        return switch (collection) {

            case "faqs" -> faqRepository.findById(mongoId)
                    .map(f -> f.getQuestion() + " " + f.getAnswer())
                    .orElse(null);

            case "product_docs" -> productDocRepository.findById(mongoId)
                    .map(doc -> switch (field) {
                        case "overview" -> doc.getOverview();
                        case "usageGuide" -> doc.getUsageGuide();
                        case "limitations" -> doc.getLimitations();
                        default -> null;
                    })
                    .orElse(null);

            case "support_tickets" -> supportTicketRepository.findById(mongoId)
                    .map(SupportTicketEntity::getIssue)
                    .orElse(null);

            case "policies" -> policyRepository.findById(mongoId)
                    .map(PolicyEntity::getContent)
                    .orElse(null);

            default -> null;
        };
    }
}
