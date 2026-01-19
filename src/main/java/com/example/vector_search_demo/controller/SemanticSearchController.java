package com.example.vector_search_demo.controller;

import com.example.vector_search_demo.dto.SearchResultDto;
import com.example.vector_search_demo.dto.SemanticSearchRequest;
import com.example.vector_search_demo.entity.TextDocument;
import com.example.vector_search_demo.service.SemanticSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SemanticSearchController {

    private final SemanticSearchService searchService;

    @PostMapping()
    public List<SearchResultDto> search(
            @RequestBody SemanticSearchRequest request
    ) {
        return searchService.search(
                request.getQuery(),
                request.getTopK(),
                request.getDomain(),
                request.getCategory()
        );
    }
}
