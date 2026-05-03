package com.nelongram.chatservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageResponse(
	UUID id,
	UUID chatId,
	UUID senderId,
	String content,
	String status,
	LocalDateTime sentAt
) {
}