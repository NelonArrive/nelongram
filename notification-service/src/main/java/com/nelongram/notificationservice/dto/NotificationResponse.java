package com.nelongram.notificationservice.dto;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public record NotificationResponse(
	UUID id,
	String type,
	Map<String, Object> payload,
	boolean isRead,
	LocalDateTime createdAt
) {
}