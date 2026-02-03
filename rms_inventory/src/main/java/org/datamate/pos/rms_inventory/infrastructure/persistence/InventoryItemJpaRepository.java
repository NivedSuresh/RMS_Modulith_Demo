package org.datamate.pos.rms_inventory.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA Repository for InventoryItemJpaEntity.
 */
@Repository
interface InventoryItemJpaRepository extends JpaRepository<InventoryItemJpaEntity, UUID> {

    Optional<InventoryItemJpaEntity> findByProductId(String productId);

    boolean existsByProductId(String productId);
}
