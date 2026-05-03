package com.nelongram.chatservice.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_members")
@Getter
@Setter
public class ChatMember {
	
	@EmbeddedId
	private ChatMemberId id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@MapsId("chatId")
	@JoinColumn(name = "chat_id")
	private Chat chat;
	
	@Column(name = "joined_at", nullable = false)
	private LocalDateTime joinedAt;
	
	@PrePersist
	protected void onCreate() {
		joinedAt = LocalDateTime.now();
	}
}