package com.example.springai_rag.memory;

import java.util.concurrent.ConcurrentHashMap;


import java.util.Map;

public class InMemoryConversationStore {
    private final Map<String, InChatMemory> conversations = new ConcurrentHashMap<>();
    private final int maxMessages;

    public InMemoryConversationStore(int maxMessages) {
        this.maxMessages = maxMessages;
    }

    public InChatMemory getOrCreateMemory(String sessionId) {
        return conversations.computeIfAbsent(sessionId, k -> new InChatMemory());
    }
}