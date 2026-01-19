package com.example.vector_search_demo.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SemanticSearchRequest {

    private String query;
    private int topK = 3; // default
    private String domain;     // optional
    private String category;   // optional
}

