package com.example.semantic_search.service;

import com.example.semantic_search.domain.DocumentEntity;
import com.example.semantic_search.dto.CreateDocumentRequest;
import com.example.semantic_search.embedding.EmbeddingService;
import com.example.semantic_search.repository.DocumentRepository;
import com.example.semantic_search.vector.QdrantService;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final EmbeddingService embeddingService;
    private final QdrantService qdrantService;

    public DocumentService(
            DocumentRepository documentRepository,
            EmbeddingService embeddingService,
            QdrantService qdrantService
    ) {
        this.documentRepository = documentRepository;
        this.embeddingService = embeddingService;
        this.qdrantService = qdrantService;
    }

    public DocumentEntity saveDocument(CreateDocumentRequest request) {

        //Save document in MongoDB
        DocumentEntity doc = documentRepository.save(
                new DocumentEntity(
                        request.getTitle(),
                        request.getSummary(),
                        request.getContent()
                )
        );

        //Embed EACH FIELD separately
        embedAndUpsert(doc.getId(), "title", request.getTitle());
        embedAndUpsert(doc.getId(), "summary", request.getSummary());
        embedAndUpsert(doc.getId(), "content", request.getContent());

        return doc;
    }

    private void embedAndUpsert(
            ObjectId documentId,
            String fieldName,
            String text
    ) {
        if (text == null || text.isBlank()) {
            return;
        }

        float[] embedding = embeddingService.embed(text);

        qdrantService.upsertVector(
                embedding,
                documentId,
                "documents",
                fieldName
        );
    }
}
