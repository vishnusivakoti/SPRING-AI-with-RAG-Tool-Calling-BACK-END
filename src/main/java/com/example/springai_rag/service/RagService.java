package com.example.springai_rag.service;

import com.example.springai_rag.dto.RagSearchResponse;
import com.example.springai_rag.util.Chunker;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RagService {
    private final Tika tika = new Tika();
    private final Map<String, List<String>> documentChunks = new ConcurrentHashMap<>();
    private static final int CHUNK_SIZE = 200;

    public void uploadDocument(MultipartFile file) throws IOException {
        String text = null;
		try {
			text = tika.parseToString(file.getInputStream());
		} catch (IOException e) {
			e.printStackTrace();
		} catch (TikaException e) {
			e.printStackTrace();
		}
        List<String> chunks = Chunker.chunk(text, CHUNK_SIZE);
        String docId = file.getOriginalFilename() + "_" + System.currentTimeMillis();
        documentChunks.put(docId, chunks);
        System.out.println("[RagService] Processed document: " + docId + " into " + chunks.size() + " chunks");
    }

    public RagSearchResponse search(String query) {
        List<String> relevantChunks = new ArrayList<>();
        String queryLower = query.toLowerCase();
        
        for (List<String> chunks : documentChunks.values()) {
            for (String chunk : chunks) {
                if (chunk.toLowerCase().contains(queryLower) || 
                    Arrays.stream(queryLower.split("\\s+"))
                          .anyMatch(word -> chunk.toLowerCase().contains(word))) {
                    relevantChunks.add(chunk);
                }
            }
        }
        
        return new RagSearchResponse(relevantChunks.isEmpty() ? 
            List.of("No relevant content found for: " + query) : relevantChunks);
    }
}