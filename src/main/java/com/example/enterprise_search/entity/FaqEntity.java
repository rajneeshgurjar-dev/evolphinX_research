package com.example.enterprise_search.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document("faqs")
public class FaqEntity {

    @Id
    private String id;

    private String question;
    private String answer;
}