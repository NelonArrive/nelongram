package com.nelongram.chatservice.service;

import com.nelongram.chatservice.domain.*;
import com.nelongram.chatservice.dto.*;
import com.nelongram.chatservice.exception.ChatNotFoundException;
import com.nelongram.chatservice.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ChatService {
	
	private final ChatRepository chatRepository;
	private final ChatMemberRepository chatMemberRepository;
	
	public ChatService(ChatRepository chatRepository,
	                   ChatMemberRepository chatMemberRepository) {
		this.chatRepository = chatRepository;
		this.chatMemberRepository = chatMemberRepository;
	}
	
	@Transactional
	public ChatResponse createOrGetDirectChat(UUID currentUserId, CreateChatRequest request) {
		// Не создаём дубль если чат уже существует
		return chatRepository.findDirectChat(currentUserId, request.recipientId())
			.map(this::toResponse)
			.orElseGet(() -> {
				Chat chat = new Chat();
				chat = chatRepository.save(chat);
				
				addMember(chat, currentUserId);
				addMember(chat, request.recipientId());
				
				return toResponse(chat);
			});
	}
	
	public List<ChatResponse> getUserChats(UUID userId) {
		return chatRepository.findAllByUserId(userId)
			.stream()
			.map(this::toResponse)
			.toList();
	}
	
	public boolean isMember(UUID chatId, UUID userId) {
		return chatMemberRepository.existsByIdChatIdAndIdUserId(chatId, userId);
	}
	
	private void addMember(Chat chat, UUID userId) {
		ChatMember member = new ChatMember();
		member.setId(new ChatMemberId(chat.getId(), userId));
		member.setChat(chat);
		chatMemberRepository.save(member);
	}
	
	private ChatResponse toResponse(Chat chat) {
		List<UUID> memberIds = chatMemberRepository
			.findByIdChatId(chat.getId())
			.stream()
			.map(m -> m.getId().getUserId())
			.toList();
		return new ChatResponse(chat.getId(), memberIds, chat.getCreatedAt());
	}
	
	public Chat getById(UUID chatId) {
		return chatRepository.findById(chatId)
			.orElseThrow(() -> new ChatNotFoundException(chatId));
	}
}