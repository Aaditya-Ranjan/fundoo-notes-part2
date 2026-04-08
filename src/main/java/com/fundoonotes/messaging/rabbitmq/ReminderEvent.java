package com.fundoonotes.messaging.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * ReminderEvent - message payload for RabbitMQ reminder queue
 *
 * Study note: Message payload is "actual data sent inside the message,
 * often JSON text or a DTO-like object."
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReminderEvent implements Serializable {
    private Long noteId;
    private Long userId;
    private String userEmail;
    private String noteTitle;
    private LocalDateTime reminderTime;
    private String reminderMessage;
}
