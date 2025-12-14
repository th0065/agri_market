// src/main/java/com/groupeisi/syncservice/service/CouchDBChangeFeedService.java
package com.groupeisi.syncservice.service;

import com.groupeisi.syncservice.repository.DocumentMetadataRepository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;

@Service
public class CouchDBChangeFeedService {

    @Autowired
    private WebClient couchDbWebClient;

    @Autowired
    private SynchronizationService synchronizationService;

    @Autowired
    private DocumentMetadataRepository metadataRepository;

    private String lastKnownSequence = "0";

    @Value("${couchdb.database-name}")
    private String databaseName;

    @PostConstruct
    public void init() {
        // Récupérer le dernier 'seq' traité pour reprendre là où nous nous sommes arrêtés (Résilience)
        metadataRepository.findTopByOrderByLastSeqDesc().ifPresent(metadata -> {
            this.lastKnownSequence = metadata.getLastSeq();
            System.out.println("Reprise du CouchDB Change Feed à partir de la séquence: " + lastKnownSequence);
        });

        // Démarrer l'écoute dans un thread séparé (non bloquant)
        startListeningToChangeFeed();
    }

    /**
     * Utilise WebClient pour une connexion Long-Polling au Change Feed de CouchDB.
     */
    private void startListeningToChangeFeed() {
        // Paramètres pour le long-polling
        // feed=longpoll : La requête reste ouverte jusqu'à ce qu'un changement se produise.
        // since=X : Commence à partir du dernier numéro de séquence.
        // include_docs=true : Retourne le corps complet du document avec le changement.
        String uri = "/_changes?feed=longpoll&since=" + lastKnownSequence + "&include_docs=true";

        couchDbWebClient.get()
                .uri(uri)
                .retrieve()
                .bodyToFlux(JsonNode.class) // Lit chaque ligne (chaque changement) comme un JsonNode
                .subscribe(
                        this::processChange,
                        error -> {
                            System.err.println("Erreur de connexion au CouchDB Change Feed. Redémarrage dans 5s: " + error.getMessage());
                            // Logique de redémarrage après erreur (ex: si le serveur CouchDB tombe)
                            try { Thread.sleep(5000); } catch (InterruptedException e) {}
                            startListeningToChangeFeed();
                        }
                );
    }

    /**
     * Traite un événement de changement unique.
     */
    private void processChange(JsonNode change) {
        if (change.has("results")) {
            // Dans le mode long-polling, CouchDB retourne un objet JSON qui contient un tableau 'results'
            JsonNode results = change.get("results");
            for (JsonNode result : results) {
                String docId = result.get("id").asText();
                String rev = result.get("changes").get(0).get("rev").asText();
                String seq = result.get("seq").asText();
                JsonNode doc = result.get("doc"); // Le corps du document CouchDB

                // Transmettre au service de synchronisation
                try {
                    synchronizationService.handleCouchDBChange(docId, rev, seq, doc);
                } catch (Exception e) {
                    System.err.println("Erreur de traitement du document " + docId + ": " + e.getMessage());
                    // Logique pour marquer l'échec et continuer
                }
            }
            // Mettre à jour la séquence pour le prochain appel
            this.lastKnownSequence = change.get("last_seq").asText();
            // Redémarrer l'écoute à partir de la nouvelle séquence
            startListeningToChangeFeed();
        }
    }
}