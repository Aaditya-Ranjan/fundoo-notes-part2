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
 * "@JmsListener(destination = 'user.registration.queue')
 *  public void handleRegistration(String email) { ... }"
 *
 * How it works:
 * 1. Producer sends EmailEvent object to the queue
 * 2. ActiveMQ broker holds message until a consumer is ready
 * 3. @JmsListener picks up the message automatically
 * 4. Consumer processes it (send actual email via SMTP/Mailgun/etc.)
 * 5. Main API thread was never blocked by this work
 *
 * In production: the body of each method would call an email SDK.
 * For this project: we log the event to demonstrate the async flow.
 */
@Component
public class EmailEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmailEventConsumer.class);

    /**
     * Listens to user.registration.queue
     * Triggered after every new user registration
     */
    @JmsListener(destination = JmsConfig.REGISTRATION_QUEUE,
                 containerFactory = "jmsListenerContainerFactory")
    public void handleRegistrationEmail(EmailEvent event) {
        log.info("=== JMS CONSUMER: Registration email ===");
        log.info("To      : {}", event.getToEmail());
        log.info("Subject : {}", event.getSubject());
        log.info("Body    : {}", event.getBody());
        log.info("Type    : {}", event.getEventType());
        // In production: emailService.send(event.getToEmail(), event.getSubject(), event.getBody());
        log.info("Welcome email sent successfully to: {}", event.getToEmail());
    }

    /**
     * Listens to user.reset.queue
     * Triggered when user requests password reset
     */
    @JmsListener(destination = JmsConfig.RESET_QUEUE,
                 containerFactory = "jmsListenerContainerFactory")
    public void handleResetEmail(EmailEvent event) {
        log.info("=== JMS CONSUMER: Reset email ===");
        log.info("To: {} | Body: {}", event.getToEmail(), event.getBody());
        // In production: emailService.send(...)
        log.info("Reset email sent to: {}", event.getToEmail());
    }

    /**
     * Listens to note.notification.queue
     * Triggered for note-related activity notifications
     */
    @JmsListener(destination = JmsConfig.NOTIFICATION_QUEUE,
                 containerFactory = "jmsListenerContainerFactory")
    public void handleNoteNotification(EmailEvent event) {
        log.info("=== JMS CONSUMER: Note notification ===");
        log.info("To: {} | Message: {}", event.getToEmail(), event.getBody());
        // In production: pushNotificationService.send(...) or emailService.send(...)
        log.info("Note notification delivered to: {}", event.getToEmail());
    }
}
