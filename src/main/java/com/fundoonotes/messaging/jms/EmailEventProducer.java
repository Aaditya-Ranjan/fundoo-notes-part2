package com.fundoonotes.messaging.jms;

import com.fundoonotes.config.JmsConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

/**
 * EmailEventProducer - publishes email events to JMS queues using JmsTemplate
 *
 * Study note from doc:
 * "After user registration, push a 'send verification mail' message
 *  instead of sending the mail inside the request thread."
 *
 * Flow: UserServiceImpl.register() -> publishWelcomeEmail() -> queue -> EmailEventConsumer
 */
@Service
public class EmailEventProducer {

    private static final Logger log = LoggerFactory.getLogger(EmailEventProducer.class);
    private final JmsTemplate jmsTemplate;

    public EmailEventProducer(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    /** Publish welcome email event after user registration */
    public void publishWelcomeEmail(String toEmail, String firstName) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(toEmail)
                .subject("Welcome to Fundoo Notes!")
                .body("Hello " + firstName + ", your account has been created successfully.")
                .eventType("WELCOME")
                .build();
        jmsTemplate.convertAndSend(JmsConfig.REGISTRATION_QUEUE, event);
        log.info("Welcome email event published to queue: {} for: {}",
                JmsConfig.REGISTRATION_QUEUE, toEmail);
    }

    /** Publish reset password email event */
    public void publishResetEmail(String toEmail, String resetCode) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(toEmail)
                .subject("Fundoo Notes - Reset Your Password")
                .body("Your password reset code: " + resetCode + " (valid 10 minutes)")
                .eventType("RESET_PASSWORD")
                .build();
        jmsTemplate.convertAndSend(JmsConfig.RESET_QUEUE, event);
        log.info("Reset email event published for: {}", toEmail);
    }

    /** Publish general note activity notification */
    public void publishNoteNotification(String toEmail, String message) {
        EmailEvent event = EmailEvent.builder()
                .toEmail(toEmail)
                .subject("Fundoo Notes - Activity Notification")
                .body(message)
                .eventType("NOTE_NOTIFICATION")
                .build();
        jmsTemplate.convertAndSend(JmsConfig.NOTIFICATION_QUEUE, event);
        log.info("Note notification event published for: {}", toEmail);
    }
}
