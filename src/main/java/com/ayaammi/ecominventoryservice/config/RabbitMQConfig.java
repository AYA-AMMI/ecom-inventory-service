package com.ayaammi.ecominventoryservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbitmq.client.RabbitAmqpTemplate;
import org.springframework.amqp.rabbitmq.client.config.RabbitAmqpListenerContainerFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;

import java.time.Duration;

@Configuration
public class RabbitMQConfig {

    public static final String INVENTORY_QUEUE = "order.placed.inventory";
    public static final String INVENTORY_DLQ = "order.placed.inventory.dlq";

    @Bean
    public Queue inventoryQueue() {
        return QueueBuilder.durable(INVENTORY_QUEUE).build();
    }

    @Bean
    public Queue inventoryDlq() {
        return QueueBuilder.durable(INVENTORY_DLQ).build();
    }

    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RetryTemplate rabbitRetryTemplate() {
        RetryPolicy policy = RetryPolicy.builder()
                .maxRetries(2) // 1 essai initial + 2 retries = 3 tentatives
                .delay(Duration.ofSeconds(1))
                .build();
        return new RetryTemplate(policy);
    }

    @Bean
    public RabbitAmqpListenerContainerFactory rabbitListenerContainerFactory(
            org.springframework.amqp.rabbitmq.client.AmqpConnectionFactory connectionFactory,
            MessageConverter jacksonMessageConverter,
            RabbitAmqpTemplate rabbitAmqpTemplate,
            RetryTemplate rabbitRetryTemplate) {
        RabbitAmqpListenerContainerFactory factory = new RabbitAmqpListenerContainerFactory(connectionFactory);
        factory.setMessageConverter(jacksonMessageConverter);
        factory.setRetryTemplate(rabbitRetryTemplate);
        factory.setRecoveryCallback(context -> {
            Object payload = context.getAttribute("message");
            if (payload != null) {
                rabbitAmqpTemplate.convertAndSend(INVENTORY_DLQ, payload);
            }
            return null;
        });
        return factory;
    }
}
