package com.example.enterprise_search.controller;

import com.example.enterprise_search.dto.SemanticSearchRequest;
import com.example.enterprise_search.dto.SemanticSearchResponse;
import com.example.enterprise_search.service.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SemanticSearchController {

    private final SemanticSearchService semanticSearchService;

    @PostMapping
    public List<SemanticSearchResponse> search(
            @RequestBody SemanticSearchRequest request
    ) {
        return semanticSearchService.search(request);
    }
}
