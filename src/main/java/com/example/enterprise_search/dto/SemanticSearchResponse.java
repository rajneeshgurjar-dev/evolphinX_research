package com.example.enterprise_search.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SemanticSearchResponse {

    private String collection;
    private String documentId;
    private String field;

    private double score;
    private String source;

    private String matchedText;
}