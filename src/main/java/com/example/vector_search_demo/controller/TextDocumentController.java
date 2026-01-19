package com.example.vector_search_demo.controller;

import com.example.vector_search_demo.dto.TextInsertRequest;
import com.example.vector_search_demo.entity.TextDocument;
import com.example.vector_search_demo.service.TextDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class TextDocumentController {

    private final TextDocumentService documentService;

    @PostMapping
    public TextDocument insert(@RequestBody TextInsertRequest request) {
        return documentService.save(request.getText(),request.getDomain(),
                request.getCategory());
    }
}
