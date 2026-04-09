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
 * "@RabbitListener(queues = 'reminder.queue') listens for messages.
 *  Consumer: Application code listening for messages."
 *
 * Processing happens asynchronously in a separate thread.
 * In production: send actual email/push notification to user.
 */
@Component
public class ReminderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReminderEventConsumer.class);

    /**
     * Consume reminder events from reminder.queue
     * Triggered when ReminderEventProducer.publishReminderEvent() is called
     */
    @RabbitListener(queues = RabbitMQConfig.REMINDER_QUEUE)
    public void consumeReminderEvent(ReminderEvent event) {
        log.info("RABBITMQ CONSUMER: Received reminder event for noteId: {} userId: {}",
                event.getNoteId(), event.getUserId());
        log.info("Reminder time: {} | Note: {}", event.getReminderTime(), event.getNoteTitle());

        // === In production: send email, push notification, or SMS ===
        // notificationService.sendReminder(event.getUserEmail(), event.getMessage());
        log.info("Reminder notification processed for user: {}", event.getUserEmail());
    }

    /**
     * Consume audit events from audit.queue
     * Triggered when any audit action is published
     */
    @RabbitListener(queues = RabbitMQConfig.AUDIT_QUEUE)
    public void consumeAuditEvent(AuditEvent event) {
        log.info("RABBITMQ CONSUMER: Audit event received → action: {} | userId: {} | resource: {} id: {}",
                event.getAction(), event.getUserId(),
                event.getResourceType(), event.getResourceId());

        // === In production: save to audit log table or ElasticSearch ===
        // auditRepository.save(mapToAuditLog(event));
        log.info("Audit event logged at: {}", event.getTimestamp());
    }
}
