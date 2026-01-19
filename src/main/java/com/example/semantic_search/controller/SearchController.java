package com.example.semantic_search.controller;

import com.example.semantic_search.dto.SearchRequest;
import com.example.semantic_search.dto.SearchResponse;
import com.example.semantic_search.service.SearchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping
    public List<SearchResponse> search(
            @RequestBody SearchRequest request
    ) {
        return searchService.search(
                request.getQuery(),
                request.getLimit()
        );
    }
}
