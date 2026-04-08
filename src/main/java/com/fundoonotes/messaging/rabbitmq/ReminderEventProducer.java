package com.fundoonotes.messaging.rabbitmq;

import com.fundoonotes.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

/**
 * ReminderEventProducer - publishes reminder and audit events to RabbitMQ
 *
 * Study note from doc:
 * "After a reminder is created, push a 'schedule reminder notification' message."
 *
 * Flow:
 * NoteService.createReminder() -> publishReminderEvent() -> notes.exchange
 *   -> routing key "reminder.created" -> reminder.queue -> ReminderEventConsumer
 */
@Service
public class ReminderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(ReminderEventProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public ReminderEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publish reminder event to notes.exchange with routing key "reminder.created"
     * Exchange routes it to reminder.queue via the binding configured in RabbitMQConfig
     */
    public void publishReminderEvent(Long noteId, Long userId, String userEmail,
                                     String noteTitle, LocalDateTime reminderTime) {
        ReminderEvent event = ReminderEvent.builder()
                .noteId(noteId)
                .userId(userId)
                .userEmail(userEmail)
                .noteTitle(noteTitle)
                .reminderTime(reminderTime)
                .reminderMessage("Reminder for note: " + noteTitle)
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTES_EXCHANGE,
                RabbitMQConfig.REMINDER_ROUTING_KEY,
                event);
        log.info("Reminder event published to exchange: {} | routing key: {} | noteId: {}",
                RabbitMQConfig.NOTES_EXCHANGE, RabbitMQConfig.REMINDER_ROUTING_KEY, noteId);
    }

    /**
     * Publish audit event for background activity logging
     * Routing key "note.activity" routes to audit.queue
     */
    public void publishAuditEvent(Long userId, Long noteId, String action, String details) {
        AuditEvent event = AuditEvent.builder()
                .userId(userId)
                .noteId(noteId)
                .action(action)
                .timestamp(LocalDateTime.now())
                .details(details)
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTES_EXCHANGE,
                RabbitMQConfig.AUDIT_ROUTING_KEY,
                event);
        log.info("Audit event published: action={} for noteId={} by userId={}", action, noteId, userId);
    }
}
