package com.groupeisi.notificationservice.repository;

import com.groupeisi.notificationservice.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, UUID> { }