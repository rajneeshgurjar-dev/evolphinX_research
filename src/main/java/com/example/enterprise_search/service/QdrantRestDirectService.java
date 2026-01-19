package com.example.enterprise_search.service;

import com.example.enterprise_search.dto.QdrantSearchResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
public class QdrantRestDirectService {

    private static final String COLLECTION = "enterprise_vector_index";
    private static final String QDRANT_INSERT_URL =
            "http://localhost:6333/collections/" + COLLECTION + "/points";

    private static final String QDRANT_SEARCH_URL =
            "http://localhost:6333/collections/" + COLLECTION + "/points/search";

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /* ================= INSERT ================= */

    public void insertVectorDirectly(
            List<Float> embedding,
            String collection,
            String mongoId,
            String field
    ) {

        try {
            String pointId = UUID.randomUUID().toString();

            Map<String, Object> body = Map.of(
                    "points", List.of(
                            Map.of(
                                    "id", pointId,
                                    "vector", embedding,
                                    "payload", Map.of(
                                            "mongoCollection", collection,
                                            "mongoId", mongoId,
                                            "field", field,
                                            "source", collection
                                    )
                            )
                    )
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            restTemplate.put(
                    QDRANT_INSERT_URL,
                    new HttpEntity<>(objectMapper.writeValueAsString(body), headers)
            );

            System.out.println(">>> Qdrant REST insert SUCCESS");

        } catch (Exception e) {
            throw new RuntimeException("Qdrant insert failed", e);
        }
    }

    /* ================= SEARCH ================= */

    public List<QdrantSearchResult> searchDirectly(
            List<Float> embedding,
            String domain,
            int topK
    ) {

        try {
            Map<String, Object> body = new HashMap<>();
            body.put("vector", embedding);
            body.put("limit", topK);
            body.put("with_payload", true);

            if (domain != null && !domain.isBlank()) {
                body.put("filter", Map.of(
                        "must", List.of(
                                Map.of(
                                        "key", "source",
                                        "match", Map.of("value", domain)
                                )
                        )
                ));
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request =
                    new HttpEntity<>(objectMapper.writeValueAsString(body), headers);

            ResponseEntity<JsonNode> response =
                    restTemplate.postForEntity(
                            QDRANT_SEARCH_URL,
                            request,
                            JsonNode.class
                    );

            List<QdrantSearchResult> results = new ArrayList<>();

            for (JsonNode hit : response.getBody().get("result")) {

                JsonNode payload = hit.get("payload");
                if (payload == null) continue;

                results.add(
                        new QdrantSearchResult(
                                payload.get("mongoCollection").asText(),
                                payload.get("mongoId").asText(),
                                payload.get("field").asText(),
                                hit.get("score").asDouble()
                        )
                );
            }

            System.out.println(">>> Qdrant REST search SUCCESS");
            return results;

        } catch (Exception e) {
            throw new RuntimeException("Qdrant search failed", e);
        }
    }
}
