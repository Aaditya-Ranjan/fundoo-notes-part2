package com.fundoonotes.messaging.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * ReminderEvent - AMQP message payload for reminder queue
 * Serialized as JSON by Jackson2JsonMessageConverter
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderEvent {
    private Long noteId;
    private Long userId;
    private String userEmail;
    private String noteTitle;
    private LocalDateTime reminderTime;
    private String eventType; // "REMINDER_CREATED", "REMINDER_UPDATED", "REMINDER_DELETED"
}
