package com.example.vector_search_demo.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TextInsertRequest {
    private String text;
    private String domain;
    private String category;
}