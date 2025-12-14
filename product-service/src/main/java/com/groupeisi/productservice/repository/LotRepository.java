// src/main/java/com/groupeisi/productservice/repository/LotRepository.java
package com.groupeisi.productservice.repository;

import com.groupeisi.productservice.entity.Lot;
import com.groupeisi.productservice.entity.LotStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface LotRepository extends JpaRepository<Lot, UUID> {

    // Pour le catalogue : trouver tous les lots disponibles
    List<Lot> findByStatut(LotStatus status);

    // Pour un producteur : voir son stock
    List<Lot> findByProducteurId(UUID producteurId);

    // Pour la recherche par produit et disponible
    List<Lot> findByProductIdAndStatut(UUID productId, LotStatus status);
}