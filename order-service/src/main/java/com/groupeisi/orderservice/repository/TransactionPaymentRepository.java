// order-service/src/main/java/com/groupeisi/orderservice/repository/TransactionPaymentRepository.java
package com.groupeisi.orderservice.repository;

import com.groupeisi.orderservice.entity.TransactionPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface TransactionPaymentRepository extends JpaRepository<TransactionPayment, UUID> {
    Optional<TransactionPayment> findByCommandeId(UUID commandeId);
    Optional<TransactionPayment> findByReferenceMM(String referenceMM);
}