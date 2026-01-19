package com.example.enterprise_search.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document("policies")
public class PolicyEntity {

    @Id
    private String id;

    private String title;
    private String content;
}