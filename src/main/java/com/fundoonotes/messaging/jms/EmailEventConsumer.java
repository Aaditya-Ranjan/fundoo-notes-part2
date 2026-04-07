package com.fundoonotes.messaging.jms;

import com.fundoonotes.config.JmsConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/**
 * EmailEventConsumer - listens to ActiveMQ queues and processes email events
 *
 * Study note from doc:
 * "Consumer / Listener: The part that receives and processes the message."
 * "@JmsListener(destination = 'user.registration.queue')"
 *
 * Async flow:
 * 1. UserService.register() → saves user → EmailEventProducer sends to queue
 * 2. API response returned to client immediately
 * 3. @JmsListener picks up the message from queue (background thread)
 * 4. Consumer processes: send actual email / log / trigger notifications
 *
 * In a real project, this would call an EmailService (JavaMail / SendGrid).
 * Here it demonstrates the pattern with detailed logging.
 *
 * containerFactory = "jmsListenerContainerFactory" links to our JmsConfig bean
 */
@Component
public class EmailEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmailEventConsumer.class);

    /**
     * Listen to registration queue → process welcome emails
     */
    @JmsListener(
            destination = JmsConfig.REGISTRATION_QUEUE,
            containerFactory = "jmsListenerContainerFactory"
    )
    public void handleRegistrationEmail(EmailEvent event) {
        log.info("=== JMS Consumer: Received REGISTRATION email event ===");
        log.info("To      : {}", event.getToEmail());
        log.info("Subject : {}", event.getSubject());
        log.info("Type    : {}", event.getEventType());

        // Simulate email sending (replace with JavaMail / SendGrid in production)
        processEmail(event);

        log.info("=== JMS Consumer: Welcome email processed for: {} ===",
                event.getToEmail());
    }

    /**
     * Listen to reset queue → process password reset emails
     */
    @JmsListener(
            destination = JmsConfig.RESET_QUEUE,
            containerFactory = "jmsListenerContainerFactory"
    )
    public void handlePasswordResetEmail(EmailEvent event) {
        log.info("=== JMS Consumer: Received RESET email event ===");
        log.info("To      : {}", event.getToEmail());
        log.info("Subject : {}", event.getSubject());

        processEmail(event);

        log.info("=== JMS Consumer: Reset email processed for: {} ===",
                event.getToEmail());
    }

    /**
     * Listen to notification queue → process general notifications
     */
    @JmsListener(
            destination = JmsConfig.NOTIFICATION_QUEUE,
            containerFactory = "jmsListenerContainerFactory"
    )
    public void handleNotificationEmail(EmailEvent event) {
        log.info("=== JMS Consumer: Received NOTIFICATION email event ===");
        log.info("To      : {}", event.getToEmail());
        log.info("Body    : {}", event.getBody());

        processEmail(event);

        log.info("=== JMS Consumer: Notification email processed for: {} ===",
                event.getToEmail());
    }

    /**
     * Central email processing method
     * In production: call JavaMailSender or third-party email API here
     */
    private void processEmail(EmailEvent event) {
        log.debug("Processing email: type={} to={}", event.getEventType(), event.getToEmail());
        // JavaMailSender.send(buildMimeMessage(event)) ← real impl
        log.info("Email dispatched successfully to: {}", event.getToEmail());
    }
}
