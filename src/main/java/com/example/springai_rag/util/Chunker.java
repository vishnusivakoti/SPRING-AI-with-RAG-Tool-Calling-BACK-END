package com.example.springai_rag.util;

import java.util.ArrayList;
import java.util.List;

public class Chunker {
    public static List<String> chunk(String text, int maxTokens) {
        String[] words = text.split("\\s+");
        List<String> chunks = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        int count = 0;
        
        for (String word : words) {
            if (count > 0 && count >= maxTokens) {
                chunks.add(sb.toString().trim());
                sb = new StringBuilder();
                count = 0;
            }
            sb.append(word).append(" ");
            count++;
        }
        
        if (sb.length() > 0) {
            chunks.add(sb.toString().trim());
        }
        
        return chunks;
    }
}