package org.datamate.pos.rms_inventory.application.port.out;

import org.datamate.pos.rms_inventory.domain.model.InventoryItem;

import java.util.Optional;
import java.util.UUID;

/**
 * Output Port for InventoryItem persistence.
 */
public interface InventoryRepository {

    InventoryItem save(InventoryItem item);

    Optional<InventoryItem> findById(UUID id);

    Optional<InventoryItem> findByProductId(String productId);

    boolean existsByProductId(String productId);
}
