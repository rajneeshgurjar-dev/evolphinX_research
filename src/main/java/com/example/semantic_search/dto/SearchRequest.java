package com.example.semantic_search.dto;

public class SearchRequest {

    private String query;
    private int limit = 5;

    public SearchRequest() {}

    public String getQuery() {
        return query;
    }

    public int getLimit() {
        return limit;
    }
}