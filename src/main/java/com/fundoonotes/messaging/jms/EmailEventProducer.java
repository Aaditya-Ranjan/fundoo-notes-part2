package com.fundoonotes.messaging.jms;

import com.fundoonotes.config.JmsConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

/**
 * EmailEventProducer - publishes email events to JMS queues
 *
 * Study note from doc:
 * "Producer: The part of the application that sends a message."
 * "After user registration, push a 'send verification mail' message
 *  instead of sending the mail inside the request thread."
 *
 * Why async?
 * - Client gets 201 CREATED immediately without waiting for email delivery
 * - Email sending is a side effect, not core registration logic
 * - If mail server is slow, API response is NOT affected
 */
@Service
public class EmailEventProducer {

    private static final Logger log = LoggerFactory.getLogger(EmailEventProducer.class);

    private final JmsTemplate jmsTemplate;

    public EmailEventProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    /**
     * Publish welcome/verification email event after user registration.
     * Message goes to user.registration.queue.
     * Consumer picks it up asynchronously and sends the actual email.
     */
    public void sendRegistrationEvent(String email) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(email)
                .subject("Welcome to Fundoo Notes!")
                .body("Thank you for registering. Please verify your email.")
                .eventType("WELCOME")
                .build();
        jmsTemplate.convertAndSend(JmsConfig.REGISTRATION_QUEUE, event);
        log.info("Registration email event published to queue: {} for: {}",
                JmsConfig.REGISTRATION_QUEUE, email);
    }

    /**
     * Publish password reset email event.
     */
    public void sendPasswordResetEvent(String email, String resetCode) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(email)
                .subject("Fundoo Notes - Password Reset Request")
                .body("Your password reset code is: " + resetCode + ". Expires in 10 minutes.")
                .eventType("RESET_PASSWORD")
                .build();
        jmsTemplate.convertAndSend(JmsConfig.RESET_QUEUE, event);
        log.info("Password reset email event published for: {}", email);
    }

    /**
     * Publish note notification event.
     */
    public void sendNoteNotificationEvent(String email, String message) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(email)
                .subject("Fundoo Notes - Notification")
                .body(message)
                .eventType("NOTIFICATION")
                .build();
        jmsTemplate.convertAndSend(JmsConfig.NOTIFICATION_QUEUE, event);
        log.info("Note notification event published for: {}", email);
    }
}
