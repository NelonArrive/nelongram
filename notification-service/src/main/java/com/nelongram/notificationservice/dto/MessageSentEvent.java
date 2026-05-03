package com.nelongram.notificationservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageSentEvent(
	UUID messageId,
	UUID chatId,
	UUID senderId,
	UUID recipientId,
	String content,
	LocalDateTime sentAt
) {}