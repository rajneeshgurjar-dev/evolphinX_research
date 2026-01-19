package com.example.enterprise_search.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Pointer {
    private String collection;
    private String documentId;
    private String field;
}