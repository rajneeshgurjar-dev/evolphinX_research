package com.example.enterprise_search.dto;

import lombok.Data;

@Data
public class IndexRequest {
    private String type;   // faqs | product_docs | policies | support_tickets
    private Object payload;
}