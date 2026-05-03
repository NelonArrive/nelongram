package com.nelongram.chatservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
	
	@Override
	public void configureMessageBroker(MessageBrokerRegistry registry) {
		// Клиент подписывается на /topic/chat/{chatId} и получает сообщения оттуда
		registry.enableSimpleBroker("/topic");
		
		// Клиент отправляет сообщения на /app/chat.send — префикс для @MessageMapping
		registry.setApplicationDestinationPrefixes("/app");
	}
	
	@Override
	public void registerStompEndpoints(StompEndpointRegistry registry) {
		// Точка подключения WebSocket. SockJS — fallback для браузеров без WS
		registry.addEndpoint("/ws")
			.setAllowedOriginPatterns("*")
			.withSockJS();
	}
}