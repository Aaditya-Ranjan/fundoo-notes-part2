package com.fundoonotes.messaging.rabbitmq;

import com.fundoonotes.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * ReminderEventConsumer - listens to RabbitMQ queues and processes events
 *
 * Study note from doc:
 * "@RabbitListener(queues = 'reminder.queue')
 *  public void consumeReminder(ReminderEvent event) { ... }"
 *
 * How it works:
 * 1. Producer publishes ReminderEvent to notes.exchange
 * 2. Exchange routes to reminder.queue via binding
 * 3. @RabbitListener picks up message, Spring deserializes JSON -> ReminderEvent
 * 4. Consumer sends push notification / email / in-app alert
 * 5. Main API was never blocked by this notification work
 */
@Component
public class ReminderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReminderEventConsumer.class);

    /**
     * Processes reminder events from reminder.queue
     * In production: send push notification, email, or in-app alert
     */
    @RabbitListener(queues = RabbitMQConfig.REMINDER_QUEUE)
    public void consumeReminderEvent(ReminderEvent event) {
        log.info("=== RABBITMQ CONSUMER: Reminder event received ===");
        log.info("NoteId       : {}", event.getNoteId());
        log.info("UserId       : {}", event.getUserId());
        log.info("UserEmail    : {}", event.getUserEmail());
        log.info("NoteTitle    : {}", event.getNoteTitle());
        log.info("ReminderTime : {}", event.getReminderTime());
        log.info("Message      : {}", event.getReminderMessage());
        // In production: notificationService.sendReminder(event)
        log.info("Reminder notification dispatched for noteId: {}", event.getNoteId());
    }

    /**
     * Processes audit events from audit.queue
     * Records note activity for analytics, compliance, or audit trails
     */
    @RabbitListener(queues = RabbitMQConfig.AUDIT_QUEUE)
    public void consumeAuditEvent(AuditEvent event) {
        log.info("=== RABBITMQ CONSUMER: Audit event received ===");
        log.info("Action    : {} | NoteId: {} | UserId: {}", event.getAction(), event.getNoteId(), event.getUserId());
        log.info("Timestamp : {} | Details: {}", event.getTimestamp(), event.getDetails());
        // In production: auditRepository.save(event) or analyticsService.record(event)
        log.info("Audit event recorded for action: {}", event.getAction());
    }
}
