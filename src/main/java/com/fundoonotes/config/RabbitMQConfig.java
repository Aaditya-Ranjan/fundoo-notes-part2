package com.fundoonotes.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQConfig - Exchange, Queue, Binding configuration for Fundoo Notes
 *
 * Study note from doc:
 * "Messages are usually published to an exchange first.
 *  The exchange then routes the message to one or more queues
 *  depending on the binding and routing key."
 *
 * Concepts:
 * - Exchange    : entry point for published messages
 * - Queue       : stores messages until consumed
 * - Binding     : rule connecting exchange to queue (with routing key)
 * - Routing key : string deciding where message goes
 *
 * Fundoo Notes event routing:
 *
 * notes.exchange  ──[reminder.created]──► reminder.queue
 *                 ──[audit.created]────► audit.queue
 *
 * durable = true  : queue/exchange survive broker restart
 */
@Configuration
public class RabbitMQConfig {

    // ─── Exchange ─────────────────────────────────────────────────────────────
    public static final String NOTES_EXCHANGE = "notes.exchange";

    // ─── Queue Names ──────────────────────────────────────────────────────────
    public static final String REMINDER_QUEUE = "reminder.queue";
    public static final String AUDIT_QUEUE    = "audit.queue";

    // ─── Routing Keys ─────────────────────────────────────────────────────────
    public static final String REMINDER_ROUTING_KEY = "reminder.created";
    public static final String AUDIT_ROUTING_KEY    = "audit.created";

    // ─── Exchange Bean ────────────────────────────────────────────────────────

    /**
     * DirectExchange - routes messages to queues by exact routing key match
     * durable = true ensures exchange survives RabbitMQ restart
     */
    @Bean
    public DirectExchange notesExchange() {
        return new DirectExchange(NOTES_EXCHANGE, true, false);
    }

    // ─── Queue Beans ──────────────────────────────────────────────────────────

    /**
     * Reminder queue - receives reminder events for scheduled notifications
     */
    @Bean
    public Queue reminderQueue() {
        return new Queue(REMINDER_QUEUE, true); // durable = true
    }

    /**
     * Audit queue - receives audit events for background logging
     */
    @Bean
    public Queue auditQueue() {
        return new Queue(AUDIT_QUEUE, true);
    }

    // ─── Binding Beans ────────────────────────────────────────────────────────

    /**
     * Bind reminder.queue to notes.exchange with routing key "reminder.created"
     * Message published with key "reminder.created" → delivered to reminder.queue
     */
    @Bean
    public Binding reminderBinding(Queue reminderQueue, DirectExchange notesExchange) {
        return BindingBuilder
                .bind(reminderQueue)
                .to(notesExchange)
                .with(REMINDER_ROUTING_KEY);
    }

    /**
     * Bind audit.queue to notes.exchange with routing key "audit.created"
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
     * Jackson2JsonMessageConverter - serialize/deserialize AMQP messages as JSON
     * Without this, RabbitMQ uses Java serialization (not readable in RabbitMQ UI)
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate - used by producers to publish messages
     * Uses Jackson JSON converter so messages appear as JSON in RabbitMQ Management UI
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
