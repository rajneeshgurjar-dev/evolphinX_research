package com.example.vector_search_demo.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "documents")
public class TextDocument {

    @Id
    private String id;

    private String text;

    private List<Float> embedding;

    // 🔥 METADATA
    private String domain;     // e.g. tech, sports, ai
    private String category;   // e.g. spring, mongodb, vector-search
}
