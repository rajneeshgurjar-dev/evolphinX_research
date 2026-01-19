package com.example.enterprise_search.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document("support_tickets")
public class SupportTicketEntity {

    @Id
    private String id;

    private String issue;
    private String resolution;
}
