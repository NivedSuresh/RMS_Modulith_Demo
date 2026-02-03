package org.datamate.pos.rms_inventory.infrastructure.persistence;

import org.datamate.pos.rms_inventory.domain.model.InventoryItem;
import org.springframework.stereotype.Component;

/**
 * Mapper between InventoryItem domain model and JPA entity.
 */
@Component
public class InventoryMapper {

    public InventoryItemJpaEntity toJpaEntity(InventoryItem item) {
        return new InventoryItemJpaEntity(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getQuantityInStock(),
                item.getReservedQuantity(),
                item.getLastUpdated()
        );
    }

    public InventoryItem toDomainModel(InventoryItemJpaEntity entity) {
        return InventoryItem.reconstitute(
                entity.getId(),
                entity.getProductId(),
                entity.getProductName(),
                entity.getQuantityInStock(),
                entity.getReservedQuantity(),
                entity.getLastUpdated()
        );
    }
}
