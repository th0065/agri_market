package com.groupeisi.traceabilityservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;

@Configuration
public class BlockchainConfig {

    @Value("${blockchain.url}")
    private String blockchainUrl;

    /**
     * Configure et expose le client Web3j pour interagir avec le nœud Blockchain.
     */
    @Bean
    public Web3j web3j() {
        System.out.println("Connexion au nœud Blockchain: " + blockchainUrl);
        return Web3j.build(new HttpService(blockchainUrl));
    }
}