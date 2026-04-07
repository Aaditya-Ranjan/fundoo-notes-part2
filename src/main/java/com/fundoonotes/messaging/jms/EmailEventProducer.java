package com.fundoonotes.messaging.jms;

import com.fundoonotes.config.JmsConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

/**
 * EmailEventProducer - publishes email events to ActiveMQ queues
 *
 * Study note from doc:
 * "Producer: The part of the application that sends a message."
 * "After user registration, push a 'send verification mail' message
 *  instead of sending the mail inside the request thread."
 *
 * Why async?
 * - The registration API responds to the client immediately
 * - Email sending happens in the background via JMS consumer
 * - If email fails, the registration itself is not rolled back
 *
 * Usage: Call from UserService after saving user to DB
 */
@Service
public class EmailEventProducer {

    private static final Logger log = LoggerFactory.getLogger(EmailEventProducer.class);

    private final JmsTemplate jmsTemplate;

    public EmailEventProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    /**
     * Send welcome email event after user registration
     * Queue: user.registration.queue
     */
    public void sendWelcomeEmailEvent(String email, String firstName) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(email)
                .subject("Welcome to Fundoo Notes!")
                .body("Hi " + firstName + ", welcome to Fundoo Notes. Start taking notes today!")
                .eventType("WELCOME")
                .build();

        jmsTemplate.convertAndSend(JmsConfig.REGISTRATION_QUEUE, event);
        log.info("Welcome email event published to JMS queue: {} for email: {}",
                JmsConfig.REGISTRATION_QUEUE, email);
    }

    /**
     * Send password reset email event
     * Queue: user.reset.queue
     */
    public void sendPasswordResetEmailEvent(String email, String resetCode) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(email)
                .subject("Fundoo Notes - Password Reset Request")
                .body("Your password reset code is: " + resetCode +
                        ". This code expires in 10 minutes.")
                .eventType("RESET_PASSWORD")
                .build();

        jmsTemplate.convertAndSend(JmsConfig.RESET_QUEUE, event);
        log.info("Password reset email event published to JMS queue: {} for email: {}",
                JmsConfig.RESET_QUEUE, email);
    }

    /**
     * Send general note notification event
     * Queue: note.notification.queue
     */
    public void sendNoteNotificationEvent(String email, String message) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(email)
                .subject("Fundoo Notes - Notification")
                .body(message)
                .eventType("NOTIFICATION")
                .build();

        jmsTemplate.convertAndSend(JmsConfig.NOTIFICATION_QUEUE, event);
        log.info("Notification event published to JMS queue for email: {}", email);
    }
}
