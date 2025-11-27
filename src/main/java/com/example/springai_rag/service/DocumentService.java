package com.example.springai_rag.service;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Service
public class DocumentService {
    private final Tika tika = new Tika();
    private final Map<String, StringBuilder> sessionDocs = new ConcurrentHashMap<>();

    public void addDocument(String sessionId, MultipartFile file) throws IOException, TikaException {
        String text = tika.parseToString(file.getInputStream());
        System.out.println("[DocumentService] Extracted text for session " + sessionId + ":\n" + 
            (text.length() > 200 ? text.substring(0, 200) + "..." : text));
        sessionDocs.computeIfAbsent(sessionId, k -> new StringBuilder()).append("\n").append(text);
    }

    public String getSessionDocuments(String sessionId) {
        String doc = sessionDocs.getOrDefault(sessionId, new StringBuilder()).toString();
        System.out.println("[DocumentService] getSessionDocuments for session " + sessionId + ": length=" + doc.length());
        return doc;
    }

    public void clearSessionDocuments(String sessionId) {
        sessionDocs.remove(sessionId);
    }
}