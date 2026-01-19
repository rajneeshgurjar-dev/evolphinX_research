package com.example.enterprise_search.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QdrantSearchResult {

    private String mongoCollection;
    private String mongoId;
    private String field;
    private double score;
}
