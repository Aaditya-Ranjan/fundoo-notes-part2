package com.fundoonotes.config;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;

/**
 * JmsConfig - configures ActiveMQ connection and queue definitions
 *
 * Study note from doc:
 * "JMS stands for Java Message Service. It is a Java API standard for
 *  sending and receiving messages. JMS itself is not a broker. It is the
 *  programming model. The actual broker can be ActiveMQ or Artemis."
 *
 * Concepts:
 * - Producer : sends message to queue (JmsTemplate.convertAndSend)
 * - Consumer : receives from queue (@JmsListener)
 * - Queue    : point-to-point, one consumer per message
 * - Topic    : publish-subscribe, many consumers get same message
 *
 * Fundoo Notes queues:
 * - user.registration.queue  : welcome/verification email after registration
 * - user.reset.queue         : password reset email
 * - note.notification.queue  : general note activity notifications
 *
 * @EnableJms : activates @JmsListener annotation scanning
 */
@Configuration
@EnableJms
public class JmsConfig {

    // Queue name constants - used by producer and consumer
    public static final String REGISTRATION_QUEUE   = "user.registration.queue";
    public static final String RESET_QUEUE          = "user.reset.queue";
    public static final String NOTIFICATION_QUEUE   = "note.notification.queue";

    @Value("${spring.activemq.broker-url}")
    private String brokerUrl;

    @Value("${spring.activemq.user}")
    private String brokerUser;

    @Value("${spring.activemq.password}")
    private String brokerPassword;

    /**
     * ActiveMQ connection factory
     * Connects to the ActiveMQ broker at tcp://localhost:61616
     */
    @Bean
    public ActiveMQConnectionFactory connectionFactory() {
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory();
        factory.setBrokerURL(brokerUrl);
        factory.setUserName(brokerUser);
        factory.setPassword(brokerPassword);
        // Allow trusted packages for message deserialization
        factory.setTrustAllPackages(true);
        return factory;
    }

    /**
     * JmsTemplate - used by producers to send messages
     * Configured with our ActiveMQ connection factory
     */
    @Bean
    public JmsTemplate jmsTemplate(ActiveMQConnectionFactory connectionFactory) {
        JmsTemplate template = new JmsTemplate(connectionFactory);
        template.setPubSubDomain(false); // false = queue mode (point-to-point)
        return template;
    }

    /**
     * JmsListenerContainerFactory - used by @JmsListener consumers
     * Enables concurrent message processing (min 1, max 5 concurrent consumers)
     */
    @Bean
    public DefaultJmsListenerContainerFactory jmsListenerContainerFactory(
            ActiveMQConnectionFactory connectionFactory) {
        DefaultJmsListenerContainerFactory factory =
                new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setConcurrency("1-5");      // 1 to 5 concurrent consumers
        factory.setPubSubDomain(false);     // queue mode
        return factory;
    }
}
