package com.example.semantic_search.repository;

import com.example.semantic_search.domain.DocumentEntity;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentRepository
        extends MongoRepository<DocumentEntity, ObjectId> {
}
