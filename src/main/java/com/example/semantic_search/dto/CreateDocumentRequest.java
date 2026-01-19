package com.example.semantic_search.dto;

public class CreateDocumentRequest {

    private String title;
    private String summary;
    private String content;

    public CreateDocumentRequest() {}

    public String getTitle() {
        return title;
    }

    public String getSummary() {
        return summary;
    }

    public String getContent() {
        return content;
    }
}

