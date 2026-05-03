package com.nelongram.notificationservice.controller;

import com.nelongram.notificationservice.dto.NotificationResponse;
import com.nelongram.notificationservice.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
	
	private final NotificationService notificationService;
	
	public NotificationController(NotificationService notificationService) {
		this.notificationService = notificationService;
	}
	
	@GetMapping
	public List<NotificationResponse> getAll(
		@RequestHeader("X-User-Id") UUID userId
	) {
		return notificationService.getAll(userId);
	}
	
	@GetMapping("/unread")
	public List<NotificationResponse> getUnread(
		@RequestHeader("X-User-Id") UUID userId
	) {
		return notificationService.getUnread(userId);
	}
	
	@PatchMapping("/read-all")
	public ResponseEntity<Void> markAllRead(
		@RequestHeader("X-User-Id") UUID userId
	) {
		notificationService.markAllRead(userId);
		return ResponseEntity.noContent().build();
	}
}