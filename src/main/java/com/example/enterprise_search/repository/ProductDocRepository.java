package com.example.enterprise_search.repository;

import com.example.enterprise_search.entity.ProductDocEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductDocRepository extends MongoRepository<ProductDocEntity, String> {
}
