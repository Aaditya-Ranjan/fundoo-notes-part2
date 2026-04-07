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
 * "Listener:
 *  @RabbitListener(queues = 'reminder.queue')
 *  public void consumeReminder(ReminderEvent event) {
 *      // send notification, email, or push alert
 *  }"
 *
 * Async reminder flow (from doc):
 * 1. User creates reminder through Notes API
 * 2. Service saves reminder to DB
 * 3. Service publishes reminder-created event to RabbitMQ
 * 4. Consumer receives event → prepares notification
 * 5. Notification sent (email/push) → logged separately
 * 6. Main API remains responsive throughout
 */
@Component
public class ReminderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ReminderEventConsumer.class);

    /**
     * Process reminder events from reminder.queue
     * Triggered when a note reminder is created/updated/deleted
     */
    @RabbitListener(queues = RabbitMQConfig.REMINDER_QUEUE)
    public void consumeReminderEvent(ReminderEvent event) {
        log.info("=== RabbitMQ Consumer: Received REMINDER event ===");
        log.info("Event Type    : {}", event.getEventType());
        log.info("Note ID       : {}", event.getNoteId());
        log.info("User Email    : {}", event.getUserEmail());
        log.info("Note Title    : {}", event.getNoteTitle());
        log.info("Reminder Time : {}", event.getReminderTime());

        switch (event.getEventType()) {
            case "REMINDER_CREATED" -> processReminderCreated(event);
            case "REMINDER_UPDATED" -> processReminderUpdated(event);
            case "REMINDER_DELETED" -> processReminderDeleted(event);
            default -> log.warn("Unknown reminder event type: {}", event.getEventType());
        }

        log.info("=== RabbitMQ Consumer: Reminder event processed ===");
    }

    /**
     * Process audit events from audit.queue
     * Triggered for all significant note actions
     */
    @RabbitListener(queues = RabbitMQConfig.AUDIT_QUEUE)
    public void consumeAuditEvent(AuditEvent event) {
        log.info("=== RabbitMQ Consumer: Received AUDIT event ===");
        log.info("Action        : {}", event.getAction());
        log.info("User ID       : {}", event.getUserId());
        log.info("Resource ID   : {}", event.getResourceId());
        log.info("Resource Type : {}", event.getResourceType());
        log.info("Timestamp     : {}", event.getTimestamp());

        // In production: write to audit_log table or external log system
        log.info("AUDIT LOG → userId={} performed '{}' on {}#{}",
                event.getUserId(), event.getAction(),
                event.getResourceType(), event.getResourceId());

        log.info("=== RabbitMQ Consumer: Audit event recorded ===");
    }

    // ─── Reminder Processing Methods ──────────────────────────────────────────

    private void processReminderCreated(ReminderEvent event) {
        log.info("Scheduling reminder notification for note '{}' at {}",
                event.getNoteTitle(), event.getReminderTime());
        // In production: schedule a task or call notification service
        // notificationService.scheduleReminder(event.getUserEmail(), event.getReminderTime())
    }

    private void processReminderUpdated(ReminderEvent event) {
        log.info("Updating scheduled reminder for note '{}' to new time {}",
                event.getNoteTitle(), event.getReminderTime());
        // In production: cancel old scheduled task and create new one
    }

    private void processReminderDeleted(ReminderEvent event) {
        log.info("Cancelling reminder for note '{}'", event.getNoteTitle());
        // In production: cancel the scheduled task
    }
}
