package com.nelongram.chatservice.controller;

import com.nelongram.chatservice.dto.*;
import com.nelongram.chatservice.service.MessageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
	
	private final MessageService messageService;
	
	public MessageController(MessageService messageService) {
		this.messageService = messageService;
	}
	
	@GetMapping("/{chatId}")
	public List<MessageResponse> getHistory(
		@RequestHeader("X-User-Id") UUID currentUserId,
		@PathVariable UUID chatId,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size
	) {
		return messageService.getChatHistory(currentUserId, chatId, page, size);
	}
}