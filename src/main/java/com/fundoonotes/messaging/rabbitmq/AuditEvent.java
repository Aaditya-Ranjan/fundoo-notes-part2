package com.fundoonotes.messaging.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AuditEvent - message payload published to RabbitMQ audit.queue
 * Records user actions for background audit logging.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {

    private Long userId;
    private String action;        // "CREATE_NOTE", "DELETE_NOTE", "LOGIN", etc.
    private String resourceType;  // "NOTE", "USER"
    private Long resourceId;
    private LocalDateTime timestamp;
}
