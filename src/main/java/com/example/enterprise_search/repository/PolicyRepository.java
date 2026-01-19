package com.example.enterprise_search.repository;

import com.example.enterprise_search.entity.PolicyEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PolicyRepository extends MongoRepository<PolicyEntity, String> {
}
