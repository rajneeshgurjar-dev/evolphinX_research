package com.example.semantic_search.controller;

import com.example.semantic_search.domain.Faq;
import com.example.semantic_search.dto.CreateFaqRequest;
import com.example.semantic_search.service.FaqService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/faqs")
public class FaqController {

    private final FaqService faqService;

    public FaqController(FaqService faqService) {
        this.faqService = faqService;
    }

    @PostMapping
    public Faq createFaq(@RequestBody CreateFaqRequest request) {

        return faqService.saveFaq(
                request.getQuestion(),
                request.getAnswer()
        );
    }
}

