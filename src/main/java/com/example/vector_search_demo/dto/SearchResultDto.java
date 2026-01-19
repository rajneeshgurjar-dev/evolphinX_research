package com.example.vector_search_demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SearchResultDto {

    private String id;
    private String text;
    private double score;
}

