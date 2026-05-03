// ChatController.java
package com.nelongram.chatservice.controller;

import com.nelongram.chatservice.dto.*;
import com.nelongram.chatservice.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chats")
public class ChatController {
	
	private final ChatService chatService;
	
	public ChatController(ChatService chatService) {
		this.chatService = chatService;
	}
	
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ChatResponse createChat(
		@RequestHeader("X-User-Id") UUID currentUserId,
		@Valid @RequestBody CreateChatRequest request
	) {
		return chatService.createOrGetDirectChat(currentUserId, request);
	}
	
	@GetMapping
	public List<ChatResponse> getMyChats(
		@RequestHeader("X-User-Id") UUID currentUserId
	) {
		return chatService.getUserChats(currentUserId);
	}
}