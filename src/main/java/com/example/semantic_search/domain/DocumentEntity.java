package com.example.semantic_search.domain;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "documents")
public class DocumentEntity {

    @Id
    private ObjectId id;

    private String title;
    private String summary;
    private String content;

    public DocumentEntity() {}

    public DocumentEntity(String title, String summary, String content) {
        this.title = title;
        this.summary = summary;
        this.content = content;
    }

    public ObjectId getId() {
        return id;
    }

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
