package com.example.enterprise_search.repository;

import com.example.enterprise_search.entity.FaqEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FaqRepository extends MongoRepository<FaqEntity, String> {

}