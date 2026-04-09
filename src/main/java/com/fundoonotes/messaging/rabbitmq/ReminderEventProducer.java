package com.fundoonotes.messaging.rabbitmq;

import com.fundoonotes.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * ReminderEventProducer - publishes events to RabbitMQ via notes.exchange
 *
 * Study note from doc:
 * "Producer with RabbitTemplate:
 *  rabbitTemplate.convertAndSend(exchange, routingKey, event)"
 *
 * Flow:
 * NoteService.createReminder() → ReminderEventProducer.publishReminder()
 * → notes.exchange + routing key "reminder.created"
 * → reminder.queue → ReminderEventConsumer processes it async
 */
@Service
public class ReminderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(ReminderEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public ReminderEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publish a reminder-created event to notes.exchange
     * Routes to reminder.queue via "reminder.created" routing key
     */
    public void publishReminderEvent(Long noteId, Long userId,
                                     String email, String noteTitle,
                                     LocalDateTime reminderTime) {
        ReminderEvent event = ReminderEvent.builder()
                .noteId(noteId)
                .userId(userId)
                .userEmail(email)
                .noteTitle(noteTitle)
                .reminderTime(reminderTime)
                .message("Reminder for note: " + noteTitle)
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTES_EXCHANGE,
                RabbitMQConfig.REMINDER_ROUTING_KEY,
                event);

        log.info("Reminder event published → exchange: {} | key: {} | noteId: {}",
                RabbitMQConfig.NOTES_EXCHANGE, RabbitMQConfig.REMINDER_ROUTING_KEY, noteId);
    }

    /**
     * Publish an audit event to notes.exchange
     * Routes to audit.queue via "audit.event" routing key
     */
    public void publishAuditEvent(Long userId, String action,
                                  String resourceType, Long resourceId) {
        AuditEvent event = AuditEvent.builder()
                .userId(userId)
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .timestamp(LocalDateTime.now())
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTES_EXCHANGE,
                RabbitMQConfig.AUDIT_ROUTING_KEY,
                event);

        log.info("Audit event published → action: {} | resource: {} id: {}",
                action, resourceType, resourceId);
    }
}
