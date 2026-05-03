package com.nelongram.notificationservice.consumer;

import com.nelongram.notificationservice.dto.MessageSentEvent;
import com.nelongram.notificationservice.service.NotificationService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class MessageEventConsumer {
	
	private static final Logger log = LoggerFactory.getLogger(MessageEventConsumer.class);
	
	private final NotificationService notificationService;
	
	public MessageEventConsumer(NotificationService notificationService) {
		this.notificationService = notificationService;
	}
	
	@KafkaListener(
		topics = "message.sent",
		groupId = "${spring.kafka.consumer.group-id}",
		containerFactory = "kafkaListenerContainerFactory"
	)
	public void handleMessageSent(ConsumerRecord<String, MessageSentEvent> record) {
		try {
			log.info("Received message.sent event: chatId={}, senderId={}",
				record.value().chatId(), record.value().senderId());
			
			notificationService.handleMessageSent(record.value());
			
		} catch (Exception e) {
			log.error("Failed to process message.sent event: {}", record.value(), e);
		}
	}
}