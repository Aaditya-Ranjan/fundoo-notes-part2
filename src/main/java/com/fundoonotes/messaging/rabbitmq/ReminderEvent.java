package com.fundoonotes.messaging.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ReminderEvent - message payload published to RabbitMQ reminder.queue
 *
 * Study note from doc:
 * "Reminder flow:
 *  Save reminder -> publish reminder event
 *  -> notification worker processes it asynchronously."
 *
 * Contains all data the consumer needs without making DB calls.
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
    private String message;
}
