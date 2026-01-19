package com.example.enterprise_search.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Map;

@Data
@Document("vector_index")
public class VectorIndexEntity {

    @Id
    private String id;

    private float[] embedding;

    private Pointer pointer;

    private Map<String, Object> metadata;
}