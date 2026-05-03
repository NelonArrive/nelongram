package com.nelongram.chatservice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "messages")
@Getter
@Setter
public class Message {
	
	public enum Status {SENT, READ}
	
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;
	
	@Column(name = "chat_id", nullable = false)
	private UUID chatId;
	
	@Column(name = "sender_id", nullable = false)
	private UUID senderId;
	
	@Column(nullable = false)
	private String content;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Status status = Status.SENT;
	
	@Column(name = "sent_at", nullable = false, updatable = false)
	private LocalDateTime sentAt;
	
	@PrePersist
	protected void onCreate() {
		sentAt = LocalDateTime.now();
	}
}