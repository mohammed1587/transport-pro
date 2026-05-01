package com.transportpro.auth.infrastructure.out.messaging.repository;

import com.transportpro.auth.infrastructure.out.messaging.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEventEntity, UUID> {
    List<OutboxEventEntity> findByPublishedFalseOrderByCreatedAtAsc();
}
