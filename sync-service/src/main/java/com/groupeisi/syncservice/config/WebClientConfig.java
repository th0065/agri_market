// src/main/java/com/groupeisi/syncservice/config/WebClientConfig.java
package com.groupeisi.syncservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${couchdb.url}")
    private String couchdbUrl;

    @Value("${couchdb.database-name}")
    private String databaseName;

    @Value("${couchdb.username}")
    private String username;

    @Value("${couchdb.password}")
    private String password;

    @Bean
    public WebClient couchDbWebClient() {
        // Pour des raisons de performance sur le Change Feed, nous augmentons la taille du buffer
        final int size = 16 * 1024 * 1024;
        final ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(size))
                .build();

        // Ajout de l'authentification de base pour CouchDB
        String basicAuth = java.util.Base64.getEncoder().encodeToString((username + ":" + password).getBytes());

        return WebClient.builder()
                .exchangeStrategies(strategies)
                .baseUrl(couchdbUrl + "/" + databaseName) // Base URL: http://couchdb:5984/senegal_data_sync
                .defaultHeader("Authorization", "Basic " + basicAuth)
                .build();
    }
}