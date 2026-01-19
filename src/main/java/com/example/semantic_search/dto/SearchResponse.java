package com.example.semantic_search.dto;

public class SearchResponse {

    private String source;   // faqs / documents
    private String field;    // question / title / content
    private String text;     // actual text
    private double score;

    public SearchResponse(
            String source,
            String field,
            String text,
            double score
    ) {
        this.source = source;
        this.field = field;
        this.text = text;
        this.score = score;
    }

    public String getSource() {
        return source;
    }

    public String getField() {
        return field;
    }

    public String getText() {
        return text;
    }

    public double getScore() {
        return score;
    }
}
