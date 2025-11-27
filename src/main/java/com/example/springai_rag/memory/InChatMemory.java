package com.example.springai_rag.memory;

import java.util.ArrayList;
import java.util.List;

public class InChatMemory {
    private final List<String> history = new ArrayList<>();

    public void addMessage(String message) {
        history.add(message);
    }

    public List<String> getHistory() {
        return history;
    }
}