package com.nelongram.notificationservice.service;

import com.nelongram.notificationservice.domain.Notification;
import com.nelongram.notificationservice.dto.*;
import com.nelongram.notificationservice.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class NotificationService {
	
	private final NotificationRepository notificationRepository;
	
	public NotificationService(NotificationRepository notificationRepository) {
		this.notificationRepository = notificationRepository;
	}
	
	@Transactional
	public void handleMessageSent(MessageSentEvent event) {
		Notification notification = new Notification();
		notification.setUserId(event.recipientId());
		notification.setType(Notification.Type.NEW_MESSAGE);
		
		// Всё что нужно знать получателю о новом сообщении
		notification.setPayload(Map.of(
			"messageId", event.messageId().toString(),
			"chatId", event.chatId().toString(),
			"senderId", event.senderId().toString(),
			"preview", truncate(event.content(), 100)
		));
		
		notificationRepository.save(notification);
	}
	
	public List<NotificationResponse> getUnread(UUID userId) {
		return notificationRepository
			.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
			.stream()
			.map(this::toResponse)
			.toList();
	}
	
	public List<NotificationResponse> getAll(UUID userId) {
		return notificationRepository
			.findByUserIdOrderByCreatedAtDesc(userId)
			.stream()
			.map(this::toResponse)
			.toList();
	}
	
	@Transactional
	public void markAllRead(UUID userId) {
		notificationRepository.markAllAsRead(userId);
	}
	
	private String truncate(String text, int maxLen) {
		return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
	}
	
	private NotificationResponse toResponse(Notification n) {
		return new NotificationResponse(
			n.getId(), n.getType().name(),
			n.getPayload(), n.isRead(), n.getCreatedAt()
		);
	}
}