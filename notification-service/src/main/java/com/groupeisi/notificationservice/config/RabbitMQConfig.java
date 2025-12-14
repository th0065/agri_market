package com.groupeisi.notificationservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration de RabbitMQ pour le service de notification.
 * * Cette classe déclare automatiquement les Exchanges, les Queues et les Bindings
 * nécessaires au démarrage de l'application, garantissant que le service est
 * prêt à écouter les événements sans dépendre d'une création manuelle.
 */
@Configuration
public class RabbitMQConfig {

    // --- 1. Injection des noms depuis application.yml ---

    // Noms des Queues (consommées par ce service)
    @Value("${queues.order-events}")
    private String orderEventsQueueName;

    @Value("${queues.traceability-events}")
    private String traceabilityEventsQueueName;

    // Noms des Exchanges (produits par les autres services)
    @Value("${exchanges.order-exchange}")
    private String orderExchangeName;

    @Value("${exchanges.traceability-exchange}")
    private String traceabilityExchangeName;


    // --- 2. Déclarations des Queues (Consommateurs) ---

    @Bean
    public Queue orderEventsQueue() {
        // Queue durable (true) : la queue survit aux redémarrages du broker RabbitMQ
        return new Queue(orderEventsQueueName, true);
    }

    @Bean
    public Queue traceabilityEventsQueue() {
        // Queue durable (true)
        return new Queue(traceabilityEventsQueueName, true);
    }

    // --- 3. Déclarations des Exchanges (Producteurs) ---

    @Bean
    public TopicExchange orderExchange() {
        // Topic Exchange : Permet le routage basé sur des clés hiérarchiques (ex: 'order.created', 'order.updated')
        return new TopicExchange(orderExchangeName);
    }

    @Bean
    public TopicExchange traceabilityExchange() {
        return new TopicExchange(traceabilityExchangeName);
    }

    // --- 4. Déclarations des Bindings ---

    /**
     * Lie la queue des événements de commande à l'Exchange de commandes.
     * La clé de routage 'order.#' permet d'écouter tous les événements
     * dont le préfixe est 'order.' (ex: order.created, order.status.updated, etc.).
     */
    @Bean
    public Binding orderBinding(Queue orderEventsQueue, TopicExchange orderExchange) {
        return BindingBuilder.bind(orderEventsQueue)
                .to(orderExchange)
                .with("order.#");
    }

    /**
     * Lie la queue des événements de traçabilité à l'Exchange de traçabilité.
     * La clé de routage 'traceability.#' permet d'écouter tous les événements
     * dont le préfixe est 'traceability.'.
     */
    @Bean
    public Binding traceabilityBinding(Queue traceabilityEventsQueue, TopicExchange traceabilityExchange) {
        return BindingBuilder.bind(traceabilityEventsQueue)
                .to(traceabilityExchange)
                .with("traceability.#");
    }
}