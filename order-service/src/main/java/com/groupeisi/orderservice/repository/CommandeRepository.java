package com.groupeisi.orderservice.repository;

import com.groupeisi.orderservice.entity.Commande;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CommandeRepository extends JpaRepository<Commande, UUID> { }