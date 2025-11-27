package com.example.springai_rag.service;

import java.util.List;

public interface RetrievalService {
    List<String> retrieveRelevantDocuments(String query);
    List<String> retrieveRelevantDocuments(String query, String sessionId);
    public List<String> retrieveSemanticRelevantDocuments(String query, String sessionId);
}