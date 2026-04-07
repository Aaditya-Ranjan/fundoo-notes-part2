package com.fundoonotes.messaging.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * AuditEvent - AMQP message payload for audit queue
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {
    private Long userId;
    private String action;       // "NOTE_CREATED", "NOTE_UPDATED", "NOTE_DELETED"
    private Long resourceId;
    private String resourceType; // "NOTE", "USER"
    private LocalDateTime timestamp;
}
