package com.nelongram.chatservice.repository;

import com.nelongram.chatservice.domain.ChatMember;
import com.nelongram.chatservice.domain.ChatMemberId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMemberRepository extends JpaRepository<ChatMember, ChatMemberId> {
	List<ChatMember> findByIdChatId(UUID chatId);
	
	boolean existsByIdChatIdAndIdUserId(UUID chatId, UUID userId);
}