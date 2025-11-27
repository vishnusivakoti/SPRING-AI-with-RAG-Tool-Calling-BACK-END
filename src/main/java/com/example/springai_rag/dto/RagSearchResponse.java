package com.example.springai_rag.dto;

import java.util.List;

public class RagSearchResponse {
    private final List<String> chunks;

    public RagSearchResponse(List<String> chunks) {
        this.chunks = chunks;
    }

    public List<String> getChunks() {
        return chunks;
    }
}