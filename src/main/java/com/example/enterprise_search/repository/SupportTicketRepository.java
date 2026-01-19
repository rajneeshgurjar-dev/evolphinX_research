package com.example.enterprise_search.repository;

import com.example.enterprise_search.entity.SupportTicketEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SupportTicketRepository extends MongoRepository<SupportTicketEntity, String> {
}
