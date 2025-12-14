// order-service/src/main/java/com/groupeisi/orderservice/repository/LivraisonRepository.java
package com.groupeisi.orderservice.repository;

import com.groupeisi.orderservice.entity.Livraison;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface LivraisonRepository extends JpaRepository<Livraison, UUID> {
    Optional<Livraison> findByCommandeId(UUID commandeId);
}