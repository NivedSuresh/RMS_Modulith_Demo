package org.datamate.pos.rms_inventory.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity for InventoryItem persistence.
 * Stored in rms_inventory schema for module isolation.
 */
@Entity
@Table(name = "inventory_items", schema = "rms_inventory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String productId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private int quantityInStock;

    @Column(nullable = false)
    private int reservedQuantity;

    @Column(nullable = false)
    private Instant lastUpdated;
}
