package com.example.springai_rag.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import com.example.springai_rag.memory.InChatMemory;
import com.example.springai_rag.memory.InMemoryConversationStore;

@Service
public class ChatService {

	@Value("${spring.ai.azure.openai.endpoint}")
    private String azureEndpoint;
	
	@Value("${spring.ai.azure.openai.api-key}")
    private String apiKey;
    
    @Value("${spring.ai.azure.openai.chat.options.deployment-name}")
    private String deploymentName;

    ChatClient chatClient;
	JdbcChatMemoryRepository jdbcChatMemoryRepository;
	private EmbeddingModel embeddings;
    private final InMemoryConversationStore conversationStore;
    private final RetrievalService retrievalService;
    private final DocumentService documentService;
    
    
	
	public ChatService(ChatClient chatClient, JdbcChatMemoryRepository jdbcChatMemoryRepository,
			EmbeddingModel embeddings, RetrievalService retrievalService,
			DocumentService documentService) {
		super();
		this.chatClient = chatClient;
		this.jdbcChatMemoryRepository = jdbcChatMemoryRepository;
		this.embeddings = embeddings;
		this.conversationStore =  new InMemoryConversationStore(100);
		this.documentService = documentService;
		this.retrievalService = retrievalService;
	}


	public String chat(String request) {
		return chatClient.prompt()
				.user(request)
				.call()
				.content();
	}
	
	
	public String chat(String sessionId, String userMessage, boolean enableRag) {
        InChatMemory chatMemory = conversationStore.getOrCreateMemory(sessionId);
        chatMemory.addMessage("User: " + userMessage);
        
        String response;
        String lower = userMessage.toLowerCase();
        boolean refersToFile = lower.contains("file") || lower.contains("document") || 
                              lower.contains("uploaded") || lower.contains("content");

        if (refersToFile) {
            String docText = documentService.getSessionDocuments(sessionId);
            if (docText.isEmpty()) {
                response = "No file has been uploaded for this session.";
            } else {
//                List<String> relevantChunks = retrievalService.retrieveRelevantDocuments(userMessage, sessionId);
            	List<String> relevantChunks = retrievalService.retrieveSemanticRelevantDocuments(userMessage, sessionId);
                String context = String.join("\n\n", relevantChunks);
                String prompt = "Answer the user's question based on the following document content:\n\n" + 
                               context + "\n\nUser: " + userMessage;
                response = chatClient.prompt()
				                		.user(prompt)
				        				.call()
				        				.content();
            }
        }  else {
//            List<String> docs = enableRag ? retrievalService.retrieveRelevantDocuments(userMessage, sessionId) : List.of();
        	List<String> docs = enableRag ? retrievalService.retrieveSemanticRelevantDocuments(userMessage, sessionId) : List.of();
            String context = String.join("\n", chatMemory.getHistory());
            if (!docs.isEmpty()) {
                context += "\nRAG Context:\n" + String.join("\n", docs);
            }
            response = chatClient.prompt()
				            		.user(context + "\nUser: " + userMessage)
				            		.call()
				    				.content();
        }

        chatMemory.addMessage("Bot: " + response);
        while (chatMemory.getHistory().size() > 100) {
            chatMemory.getHistory().remove(0);
        }
        return response;
    }
	 
	private final RestTemplate restTemplate = new RestTemplate();
	
	public List<Message> listAllChats(){
		List<String> pastids = jdbcChatMemoryRepository.findConversationIds();
		
		List<Message> byConversationId = jdbcChatMemoryRepository.findByConversationId(pastids.get(0));
		return byConversationId;
	}
	
	
//	@PostMapping("/embed")
	 public float[] vectorize(@RequestParam String text) {
		    var request = new EmbeddingRequest(List.of(text), null);
		    var response = embeddings.call(request);
//		    return response.getEmbeddings().get(0).getVector();
		    return response.getResults().get(0).getOutput();
		  }
	 
	 
//	 @PostMapping("/embed")
	public List<Double> generateEmbedding(@RequestParam String text) {
        try {
            String url = azureEndpoint + "/openai/deployments/text-embedding-ada-002/embeddings?api-version=2023-12-01-preview";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", apiKey);
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("input", text);
            
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                List<Map<String, Object>> data = (List<Map<String, Object>>) responseBody.get("data");
                if (!data.isEmpty()) {
                    return (List<Double>) data.get(0).get("embedding");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error generating embedding: " + e.getMessage());
        }
        
        return null;
    }
	
}
