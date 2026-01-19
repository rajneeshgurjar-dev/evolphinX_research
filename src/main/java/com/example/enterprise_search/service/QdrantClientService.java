package com.example.enterprise_search.service;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class QdrantClientService {

    private static final String QDRANT_URL =
            "http://localhost:6333/collections/enterprise_vector_index/points";

    private final RestTemplate restTemplate = new RestTemplate();

    public void insertPoint(String body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(body, headers);
        restTemplate.put(QDRANT_URL, request);
    }
}
