package com.example.semantic_search.repository;

import com.example.semantic_search.domain.Faq;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FaqRepository extends MongoRepository<Faq, ObjectId> {
}