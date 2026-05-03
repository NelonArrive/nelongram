package com.nelongram.chatservice.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ChatResponse(
	UUID id,
	List<UUID> memberIds,
	LocalDateTime createdAt
) {
}