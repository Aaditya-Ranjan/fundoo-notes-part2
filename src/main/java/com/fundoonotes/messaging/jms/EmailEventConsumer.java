package com.fundoonotes.messaging.jms;

import com.fundoonotes.config.JmsConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/**
 * EmailEventConsumer - listens to JMS queues and processes email events
 *
 * Study note from doc:
 * "Consumer / Listener: The part that receives and processes the message."
 * "@JmsListener listens to a queue destination."
 *
 * Key concept:
 * - @JmsListener runs in a SEPARATE THREAD from the HTTP request thread
 * - The main API has already responded to the client before this runs
 * - If email fails here, the user registration is still successful
 *
 * In production: replace log statements with actual email sending
 * (e.g., JavaMailSender or SendGrid API)
 */
@Component
public class EmailEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmailEventConsumer.class);

    /**
     * Listens to user.registration.queue
     * Triggered automatically when EmailEventProducer.sendRegistrationEvent() publishes
     * Sends welcome/verification email to the new user
     */
    @JmsListener(destination = JmsConfig.REGISTRATION_QUEUE,
                 containerFactory = "jmsListenerContainerFactory")
    public void handleRegistrationEmail(EmailEvent event) {
        log.info("JMS CONSUMER: Processing registration email for: {}", event.getToEmail());
        log.info("Subject: {} | Type: {}", event.getSubject(), event.getEventType());
        // === In real project, call email service here ===
        // mailService.send(event.getToEmail(), event.getSubject(), event.getBody());
        log.info("Welcome email sent successfully to: {}", event.getToEmail());
    }

    /**
     * Listens to user.reset.queue
     * Triggered when user requests password reset
     * Sends password reset code to the user's email
     */
    @JmsListener(destination = JmsConfig.RESET_QUEUE,
                 containerFactory = "jmsListenerContainerFactory")
    public void handlePasswordResetEmail(EmailEvent event) {
        log.info("JMS CONSUMER: Processing password reset email for: {}", event.getToEmail());
        // === In real project ===
        // mailService.send(event.getToEmail(), event.getSubject(), event.getBody());
        log.info("Password reset email sent to: {}", event.getToEmail());
    }

    /**
     * Listens to note.notification.queue
     * Triggered for general note activity notifications
     */
    @JmsListener(destination = JmsConfig.NOTIFICATION_QUEUE,
                 containerFactory = "jmsListenerContainerFactory")
    public void handleNoteNotification(EmailEvent event) {
        log.info("JMS CONSUMER: Processing note notification for: {}", event.getToEmail());
        // === In real project ===
        // mailService.send(event.getToEmail(), event.getSubject(), event.getBody());
        log.info("Note notification sent to: {}", event.getToEmail());
    }
}
