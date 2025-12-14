// src/main/java/com/groupeisi/productservice/repository/ProductRepository.java
package com.groupeisi.productservice.repository;

import com.groupeisi.productservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    // Méthodes de recherche standard
}