package com.fundoonotes.messaging.rabbitmq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AuditEvent - payload for audit.queue; records note activity for background logging
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent implements Serializable {
    private Long userId;
    private Long noteId;
    private String action;   // CREATE, UPDATE, DELETE, PIN, ARCHIVE, TRASH
    private LocalDateTime timestamp;
    private String details;
}
