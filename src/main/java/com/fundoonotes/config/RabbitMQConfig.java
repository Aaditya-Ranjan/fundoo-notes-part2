package com.fundoonotes.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQConfig - configures exchanges, queues, bindings for RabbitMQ
 *
 * Study note from doc:
 * "In RabbitMQ, messages are published to an exchange first.
 *  The exchange routes the message to queues via bindings and routing keys."
 *
 * Concepts:
 * - Exchange    : entry point (notes.exchange)
 * - Queue       : stores messages (reminder.queue, audit.queue)
 * - Binding     : rule connecting exchange to queue via routing key
 * - Routing key : string deciding which queue the message goes to
 *
 * Fundoo Notes RabbitMQ design:
 * Exchange: notes.exchange (DirectExchange)
 *   ├── routing key "reminder.created" → reminder.queue
 *   └── routing key "audit.event"      → audit.queue
 *
 * Why DirectExchange?
 * - Routes message to the queue whose binding key exactly matches routing key
 * - Simple and predictable - good for learning
 */
@Configuration
public class RabbitMQConfig {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQConfig.class);

    // ─── Exchange name ────────────────────────────────────────────────────────
    public static final String NOTES_EXCHANGE        = "notes.exchange";

    // ─── Queue names ──────────────────────────────────────────────────────────
    public static final String REMINDER_QUEUE        = "reminder.queue";
    public static final String AUDIT_QUEUE           = "audit.queue";

    // ─── Routing keys ─────────────────────────────────────────────────────────
    public static final String REMINDER_ROUTING_KEY  = "reminder.created";
    public static final String AUDIT_ROUTING_KEY     = "audit.event";

    // ─── Exchange ─────────────────────────────────────────────────────────────

    /**
     * DirectExchange - routes messages by exact routing key match
     * durable=true means exchange survives RabbitMQ restart
     */
    @Bean
    public DirectExchange notesExchange() {
        return new DirectExchange(NOTES_EXCHANGE, true, false);
    }

    // ─── Queues ───────────────────────────────────────────────────────────────

    /**
     * reminder.queue - stores reminder events for async notification processing
     * durable=true means queue survives RabbitMQ restart (messages not lost)
     */
    @Bean
    public Queue reminderQueue() {
        return new Queue(REMINDER_QUEUE, true);
    }

    /**
     * audit.queue - stores audit events for background logging
     */
    @Bean
    public Queue auditQueue() {
        return new Queue(AUDIT_QUEUE, true);
    }

    // ─── Bindings ────────────────────────────────────────────────────────────

    /**
     * Binds reminder.queue to notes.exchange with key "reminder.created"
     * Messages published with routing key "reminder.created" go to reminder.queue
     */
    @Bean
    public Binding reminderBinding(Queue reminderQueue, DirectExchange notesExchange) {
        return BindingBuilder
                .bind(reminderQueue)
                .to(notesExchange)
                .with(REMINDER_ROUTING_KEY);
    }

    /**
     * Binds audit.queue to notes.exchange with key "audit.event"
     */
    @Bean
    public Binding auditBinding(Queue auditQueue, DirectExchange notesExchange) {
        return BindingBuilder
                .bind(auditQueue)
                .to(notesExchange)
                .with(AUDIT_ROUTING_KEY);
    }

    // ─── Message Converter ────────────────────────────────────────────────────

    /**
     * Jackson2JsonMessageConverter - converts Java objects to/from JSON for RabbitMQ
     * Without this, Spring AMQP uses Java serialization (binary, not readable)
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate - used by producers to publish messages
     * Configured with JSON converter for clean message format
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
