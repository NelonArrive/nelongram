package com.nelongram.chatservice.service;

import com.nelongram.chatservice.domain.Message;
import com.nelongram.chatservice.dto.*;
import com.nelongram.chatservice.exception.AccessDeniedException;
import com.nelongram.chatservice.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MessageService {
	
	private static final String TOPIC_MESSAGE_SENT = "message.sent";
	
	private final MessageRepository messageRepository;
	private final ChatMemberRepository chatMemberRepository;
	private final ChatService chatService;
	private final SimpMessagingTemplate messagingTemplate;  // WebSocket
	private final KafkaTemplate<String, MessageSentEvent> kafkaTemplate;
	
	public MessageService(
		MessageRepository messageRepository,
		ChatMemberRepository chatMemberRepository,
		ChatService chatService,
		SimpMessagingTemplate messagingTemplate,
		KafkaTemplate<String, MessageSentEvent> kafkaTemplate
	) {
		this.messageRepository = messageRepository;
		this.chatMemberRepository = chatMemberRepository;
		this.chatService = chatService;
		this.messagingTemplate = messagingTemplate;
		this.kafkaTemplate = kafkaTemplate;
	}
	
	@Transactional
	public MessageResponse sendMessage(UUID senderId, SendMessageRequest request) {
		// 1. Проверяем что отправитель вообще состоит в этом чате
		if (!chatService.isMember(request.chatId(), senderId)) {
			throw new AccessDeniedException("You are not a member of this chat");
		}
		
		// 2. Сохраняем сообщение в БД — это первый и самый важный шаг
		Message message = new Message();
		message.setChatId(request.chatId());
		message.setSenderId(senderId);
		message.setContent(request.content());
		Message saved = messageRepository.save(message);
		
		MessageResponse response = toResponse(saved);
		
		// 3. Доставляем онлайн-пользователям через WebSocket
		// Все клиенты подписанные на этот топик получат сообщение мгновенно
		messagingTemplate.convertAndSend(
			"/topic/chat/" + request.chatId(),
			response
		);
		
		// 4. Публикуем событие в Kafka — Notification Service узнает о новом сообщении
		// Находим получателя (второй участник чата)
		chatMemberRepository.findByIdChatId(request.chatId())
			.stream()
			.map(m -> m.getId().getUserId())
			.filter(id -> !id.equals(senderId))
			.findFirst()
			.ifPresent(recipientId -> kafkaTemplate.send(
				TOPIC_MESSAGE_SENT,
				request.chatId().toString(),  // ключ партиции — все сообщения чата в одну партицию
				new MessageSentEvent(
					saved.getId(),
					saved.getChatId(),
					saved.getSenderId(),
					recipientId,
					saved.getContent(),
					saved.getSentAt()
				)
			));
		
		return response;
	}
	
	public List<MessageResponse> getChatHistory(UUID userId, UUID chatId, int page, int size) {
		if (!chatService.isMember(chatId, userId)) {
			throw new AccessDeniedException("You are not a member of this chat");
		}
		
		return messageRepository
			.findByChatIdOrderBySentAtDesc(chatId, PageRequest.of(page, size))
			.stream()
			.map(this::toResponse)
			.toList();
	}
	
	private MessageResponse toResponse(Message m) {
		return new MessageResponse(
			m.getId(), m.getChatId(), m.getSenderId(),
			m.getContent(), m.getStatus().name(), m.getSentAt()
		);
	}
}