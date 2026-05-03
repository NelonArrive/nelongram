package com.nelongram.chatservice.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record CreateChatRequest(
	@NotNull UUID recipientId
) {}