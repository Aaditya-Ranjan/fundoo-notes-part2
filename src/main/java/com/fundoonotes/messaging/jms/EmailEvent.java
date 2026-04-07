package com.fundoonotes.messaging.jms;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * EmailEvent - message payload for JMS email queue
 *
 * Study note from doc:
 * "Message payload: The actual data sent inside the message,
 *  often JSON text or a DTO-like object."
 *
 * Implements Serializable so JMS can serialize/deserialize it over the wire.
 * Contains all data the consumer needs to send the email without DB lookup.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailEvent implements Serializable {

    private String toEmail;
    private String subject;
    private String body;
    private String eventType;   // "WELCOME", "RESET_PASSWORD", "VERIFICATION"
}
