package org.datamate.pos.rms_pos.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Spring Data JPA Repository for OrderJpaEntity.
 */
@Repository
interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {
}
