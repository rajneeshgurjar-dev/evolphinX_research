package com.example.enterprise_search.repository;

import com.example.enterprise_search.entity.VectorIndexEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface VectorIndexRepository extends MongoRepository<VectorIndexEntity, String> {
}
