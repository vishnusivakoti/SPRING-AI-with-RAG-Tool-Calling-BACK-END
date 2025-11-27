package com.example.springai_rag.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.*;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.springai_rag.service.ChatService;
import com.example.springai_rag.service.DocumentService;
import com.example.springai_rag.service.RagService;


@RestController
@CrossOrigin("*")
@RequestMapping("/api/chat/")
public class ChatController {

	private final ChatService chatService;
	private final DocumentService documentService;
    private final RagService ragService;

    public ChatController(ChatService chatService, DocumentService documentService,
			RagService ragService) {
		super();
		this.chatService = chatService;
		this.documentService = documentService;
		this.ragService = ragService;
	}

	public record ChatRequestBody(String text, boolean enableRag) {}
	
	@PostMapping("/text")
	public ResponseEntity<?> chat(@RequestBody ChatRequestBody chatRequestBody) {
		String text = chatRequestBody.text();
		if(text == null)
			{
//			System.out.println(chatRequestBody.text+"_");
				return ResponseEntity.ok("");
			}
//		return ResponseEntity.ok(Map.of("response", chatService.chat(text)));
		return ResponseEntity.ok(Map.of("response", chatService.chat("default", text, chatRequestBody.enableRag())));
	}

//	public record ImageResponse(String imageUrl) {}
//	public record ImageRequest(String prompt) {}
//	@PostMapping("/image")
//	public ImageResponse image(@RequestBody ImageRequest prompt) {
//		System.out.println(prompt.prompt());
//		ImageResponse imageResponse = new ImageResponse(prompt.prompt());
//		return imageResponse;
//	}
	
	public record FileResponse(String response) {}
	@PostMapping(path = "/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public FileResponse file(@RequestParam String sessionId, @RequestParam MultipartFile file) {
		System.out.println(file.getSize());
		
//		FileResponse fileResponse = new FileResponse(file.getOriginalFilename());
//		return fileResponse;
		try {
            documentService.addDocument(sessionId, file);
            ragService.uploadDocument(file);
            return new FileResponse("Document uploaded successfully");
        } catch (Exception e) {
            return new FileResponse(e.getMessage());
        }
	}
	
	
//	@PostMapping("/product")
//	public List<Document> getProducts(@RequestParam String text) {
//		
//		return vectorStore.similaritySearch(text);
//	}
}
