package com.example.enterprise_search.dto;

import lombok.Data;

@Data
public class SemanticSearchRequest {
    private String query;
    private String domain; // optional: faqs, product_docs, etc.
    private int topK = 5;
}
