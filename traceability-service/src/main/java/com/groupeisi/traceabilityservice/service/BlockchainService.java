package com.groupeisi.traceabilityservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.utils.Numeric;
import org.web3j.crypto.Hash;

import java.math.BigInteger;

@Service
public class BlockchainService {

    private final Web3j web3j;
    private final Credentials credentials;

    @Value("${blockchain.contract-address}")
    private String contractAddress;

    public BlockchainService(Web3j web3j,
                             @Value("${blockchain.wallet-private-key}") String privateKey) {
        this.web3j = web3j;
        // Création des Credentials à partir de la clé privée fournie dans application.yml
        // NOTE: En production, utilisez des systèmes de gestion de clés sécurisés (Vault, KMS).
        this.credentials = Credentials.create(privateKey);
        System.out.println("Compte émetteur Blockchain chargé : " + credentials.getAddress());
    }

    /**
     * Calcule le hash du payload et appelle (simule) une fonction du Smart Contract pour l'ancrer.
     */
    public String anchorData(String dataPayload) {

        // Hachage SHA-3 du contenu à ancrer
        String contentHash = Numeric.toHexString(Hash.sha3(dataPayload.getBytes()));

        // SIMULATION D'ANCRAGE: 
        try {
            // Logique réelle: Charger le contrat, appeler une fonction comme contract.anchor(contentHash).send()

            Thread.sleep(1500); // Simule le temps de minage du réseau

            // Génération d'un faux Tx Hash basé sur le contentHash pour la démo
            String simulatedTxHash = "0x" + contentHash.substring(2, 34).replace('a', 'c').toUpperCase();

            System.out.printf("[BLOCKCHAIN] Transaction envoyée. Hash Contenu: %s, Tx Hash: %s\n",
                    contentHash, simulatedTxHash);

            return simulatedTxHash;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            System.err.println("Erreur lors de l'ancrage blockchain. Vérifiez la connexion au nœud RPC: " + e.getMessage());
            return null;
        }
    }
}