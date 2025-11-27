package com.example.springai_rag.service;

import com.example.springai_rag.util.Chunker;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class SimpleRetrievalService implements RetrievalService {
    private final DocumentService documentService;
    private final SemanticSearch semanticSearch;

    public SimpleRetrievalService(DocumentService documentService, SemanticSearch semanticSearch) {
        this.documentService = documentService;
        this.semanticSearch = semanticSearch;
    }

    @Override
    public List<String> retrieveRelevantDocuments(String query) {
        return retrieveRelevantDocuments(query, "default");
    }

    @Override
    public List<String> retrieveSemanticRelevantDocuments(String query, String sessionId){
    	List<String> relevantChunks = new ArrayList<>();
        String docText = documentService.getSessionDocuments(sessionId);
        
        if (!docText.isEmpty()) {
            List<String> chunks = Chunker.chunk(docText, 150);
            System.out.println("[SimpleRetrievalService] inside");
            try {
				relevantChunks = semanticSearch.topNSimilar_2(query, chunks, 1).get();
			} catch (InterruptedException | ExecutionException e) {
				e.printStackTrace();
			}
            
            if (relevantChunks.isEmpty()) {
            	System.out.println("[SimpleRetrievalService] relevantChunks.isEmpty");
                relevantChunks.add(docText);
            }
        }
        
        return relevantChunks;
    }
    
    @Override
    public List<String> retrieveRelevantDocuments(String query, String sessionId) {
        List<String> relevantChunks = new ArrayList<>();
        String docText = documentService.getSessionDocuments(sessionId);
        
        if (!docText.isEmpty()) {
            List<String> chunks = Chunker.chunk(docText, 150);
            String queryLower = query.toLowerCase();
            
            for (String chunk : chunks) {
                if (chunk.toLowerCase().contains(queryLower) || 
                    Arrays.stream(queryLower.split("\\s+"))
                          .anyMatch(word -> chunk.toLowerCase().contains(word))) {
                    relevantChunks.add(chunk);
                }
            }
            
            if (relevantChunks.isEmpty()) {
                relevantChunks.add(docText);
            }
        }
        
        return relevantChunks;
    }
}