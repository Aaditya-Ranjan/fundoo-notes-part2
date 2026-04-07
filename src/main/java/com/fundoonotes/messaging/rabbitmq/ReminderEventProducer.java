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
 * "Producer with RabbitTemplate:
 *  rabbitTemplate.convertAndSend('notes.exchange', 'reminder.created', event)"
 *
 * Flow for reminder creation:
 * 1. Service saves reminder to DB
 * 2. Service calls publishReminderCreatedEvent()
 * 3. RabbitTemplate sends to notes.exchange with routing key "reminder.created"
 * 4. Exchange routes to reminder.queue
 * 5. @RabbitListener consumer picks up and processes notification
 *
 * Why RabbitMQ over JMS for reminders?
 * RabbitMQ supports richer routing (exchange → multiple queues),
 * retries, dead-letter queues, and scales better for complex event flows.
 */
@Service
public class ReminderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(ReminderEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public ReminderEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Publish reminder-created event
     * Exchange: notes.exchange | Routing Key: reminder.created → reminder.queue
     */
    public void publishReminderCreatedEvent(Long noteId, Long userId,
                                             String userEmail, String noteTitle,
                                             LocalDateTime reminderTime) {
        ReminderEvent event = ReminderEvent.builder()
                .noteId(noteId)
                .userId(userId)
                .userEmail(userEmail)
                .noteTitle(noteTitle)
                .reminderTime(reminderTime)
                .eventType("REMINDER_CREATED")
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTES_EXCHANGE,
                RabbitMQConfig.REMINDER_ROUTING_KEY,
                event);

        log.info("RabbitMQ: Reminder event published → exchange={} routingKey={} noteId={}",
                RabbitMQConfig.NOTES_EXCHANGE,
                RabbitMQConfig.REMINDER_ROUTING_KEY,
                noteId);
    }

    /**
     * Publish audit event for note actions
     * Exchange: notes.exchange | Routing Key: audit.created → audit.queue
     */
    public void publishAuditEvent(Long userId, String action,
                                   Long resourceId, String resourceType) {
        AuditEvent event = AuditEvent.builder()
                .userId(userId)
                .action(action)
                .resourceId(resourceId)
                .resourceType(resourceType)
                .timestamp(LocalDateTime.now())
                .build();

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.NOTES_EXCHANGE,
                RabbitMQConfig.AUDIT_ROUTING_KEY,
                event);

        log.info("RabbitMQ: Audit event published → action={} userId={} resourceId={}",
                action, userId, resourceId);
    }
}
