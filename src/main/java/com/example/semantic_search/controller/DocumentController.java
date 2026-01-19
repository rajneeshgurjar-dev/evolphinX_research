package com.example.semantic_search.controller;

import com.example.semantic_search.domain.DocumentEntity;
import com.example.semantic_search.dto.CreateDocumentRequest;
import com.example.semantic_search.service.DocumentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    public DocumentEntity createDocument(
            @RequestBody CreateDocumentRequest request
    ) {
        return documentService.saveDocument(request);
    }
}