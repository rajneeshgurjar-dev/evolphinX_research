package com.example.enterprise_search.controller;

import com.example.enterprise_search.entity.FaqEntity;
import com.example.enterprise_search.entity.PolicyEntity;
import com.example.enterprise_search.entity.ProductDocEntity;
import com.example.enterprise_search.entity.SupportTicketEntity;
import com.example.enterprise_search.service.IndexingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/index")
@RequiredArgsConstructor
public class IndexingController {

    private final IndexingService indexingService;

    @PostMapping("/faqs")
    public FaqEntity indexFaq(@RequestBody FaqEntity faq) {
        return indexingService.indexFaq(faq);
    }

    @PostMapping("/product-docs")
    public ProductDocEntity indexProductDoc(
            @RequestBody ProductDocEntity doc
    ) {
        return indexingService.indexProductDoc(doc);
    }

    @PostMapping("/support-tickets")
    public SupportTicketEntity indexTicket(
            @RequestBody SupportTicketEntity ticket
    ) {
        return indexingService.indexTicket(ticket);
    }

    @PostMapping("/policies")
    public PolicyEntity indexPolicy(
            @RequestBody PolicyEntity policy
    ) {
        return indexingService.indexPolicy(policy);
    }
}