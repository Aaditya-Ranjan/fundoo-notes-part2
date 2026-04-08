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
 * RabbitMQConfig - Exchange, Queues, Bindings, and RabbitTemplate
 *
 * Study note: Messages go to Exchange first.
 * Exchange routes to Queue based on routing key + binding.
 *
 * notes.exchange + "reminder.created" -> reminder.queue
 * notes.exchange + "note.activity"    -> audit.queue
 */
@Configuration
public class RabbitMQConfig {

    public static final String NOTES_EXCHANGE       = "notes.exchange";
    public static final String REMINDER_QUEUE       = "reminder.queue";
    public static final String AUDIT_QUEUE          = "audit.queue";
    public static final String REMINDER_ROUTING_KEY = "reminder.created";
    public static final String AUDIT_ROUTING_KEY    = "note.activity";

    @Bean
    public DirectExchange notesExchange() {
        return new DirectExchange(NOTES_EXCHANGE, true, false);
    }

    @Bean
    public Queue reminderQueue() {
        return new Queue(REMINDER_QUEUE, true);
    }

    @Bean
    public Queue auditQueue() {
        return new Queue(AUDIT_QUEUE, true);
    }

    @Bean
    public Binding reminderBinding(Queue reminderQueue, DirectExchange notesExchange) {
        return BindingBuilder.bind(reminderQueue).to(notesExchange).with(REMINDER_ROUTING_KEY);
    }

    @Bean
    public Binding auditBinding(Queue auditQueue, DirectExchange notesExchange) {
        return BindingBuilder.bind(auditQueue).to(notesExchange).with(AUDIT_ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
