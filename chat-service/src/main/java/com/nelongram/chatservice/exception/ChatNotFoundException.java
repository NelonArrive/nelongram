package com.nelongram.chatservice.exception;

import java.util.UUID;

public class ChatNotFoundException extends RuntimeException {
	public ChatNotFoundException(UUID id) {
		super("Chat not found: " + id);
	}
}