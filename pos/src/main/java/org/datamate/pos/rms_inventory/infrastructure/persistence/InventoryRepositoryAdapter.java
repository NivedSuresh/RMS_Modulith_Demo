package org.datamate.pos.rms_inventory.infrastructure.persistence;

import org.datamate.pos.rms_inventory.application.port.out.InventoryRepository;
import org.datamate.pos.rms_inventory.domain.model.InventoryItem;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter implementing the InventoryRepository port.
 */
@Component
public class InventoryRepositoryAdapter implements InventoryRepository {

    private final InventoryItemJpaRepository jpaRepository;
    private final InventoryMapper mapper;

    public InventoryRepositoryAdapter(InventoryItemJpaRepository jpaRepository, InventoryMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public InventoryItem save(InventoryItem item) {
        InventoryItemJpaEntity entity = mapper.toJpaEntity(item);
        InventoryItemJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<InventoryItem> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomainModel);
    }

    @Override
    public Optional<InventoryItem> findByProductId(String productId) {
        return jpaRepository.findByProductId(productId)
                .map(mapper::toDomainModel);
    }

    @Override
    public boolean existsByProductId(String productId) {
        return jpaRepository.existsByProductId(productId);
    }
}
