package com.example.springai_rag.config;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import com.example.springai_rag.tools.DateTimeTools;
import com.example.springai_rag.tools.DevOpesTools;

@EnableAsync
@Configuration
public class AppConfig {

	@Autowired
	JdbcChatMemoryRepository jdbcChatMemoryRepository;
	
	@Bean
	ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
		ChatMemory chatMemory = MessageWindowChatMemory.builder()
				.chatMemoryRepository(jdbcChatMemoryRepository)
				.maxMessages(10)
				.build();
		return chatClientBuilder
				.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
				.defaultTools(new DateTimeTools())
				.build();
	}
	
	@Bean
	List<ToolCallback> toolCallbacks(DevOpesTools devOpesTools , DateTimeTools datetimetools) {		// for registering the tool
		return List.of(ToolCallbacks.from(datetimetools, devOpesTools));
	}
	
	@Bean
	VectorStore vectorStore(EmbeddingModel embeddingModel) {
		return SimpleVectorStore.builder(embeddingModel).build();
	}
}
