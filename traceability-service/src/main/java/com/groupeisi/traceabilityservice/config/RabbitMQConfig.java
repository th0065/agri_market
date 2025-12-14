package com.groupeisi.traceabilityservice.config;

import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${queues.lot-ready}")
    private String lotReadyQueueName;

    @Value("${queues.traceability-event}")
    private String traceabilityEventQueueName;

    /**
     * Déclare et crée la queue 'lot.ready.queue' si elle n'existe pas.
     */
    @Bean
    public Queue lotReadyQueue() {
        // Queue(String name, boolean durable, boolean exclusive, boolean autoDelete)
        return new Queue(lotReadyQueueName, true, false, false);
    }

    /**
     * Déclare et crée la queue 'traceability.sync.queue' si elle n'existe pas.
     */
    @Bean
    public Queue traceabilityEventQueue() {
        return new Queue(traceabilityEventQueueName, true, false, false);
    }
}