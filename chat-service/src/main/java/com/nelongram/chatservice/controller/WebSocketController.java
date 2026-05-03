package com.nelongram.chatservice.controller;

import com.nelongram.chatservice.dto.*;
import com.nelongram.chatservice.service.MessageService;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
public class WebSocketController {
	
	private final MessageService messageService;
	
	public WebSocketController(MessageService messageService) {
		this.messageService = messageService;
	}
	
	@MessageMapping("/chat.send")
	public void sendMessage(
		SendMessageRequest request,
		SimpMessageHeaderAccessor headerAccessor
	) {
		// X-User-Id прокидывается Gateway и доступен через нативные заголовки STOMP
		String userIdStr = (String) headerAccessor
			.getSessionAttributes()
			.get("userId");
		
		UUID senderId = UUID.fromString(userIdStr);
		messageService.sendMessage(senderId, request);
	}
}