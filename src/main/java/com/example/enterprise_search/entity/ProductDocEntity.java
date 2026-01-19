package com.example.enterprise_search.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document("product_docs")
public class ProductDocEntity {

    @Id
    private String id;

    private String productName;
    private String overview;
    private String usageGuide;
    private String limitations;
}