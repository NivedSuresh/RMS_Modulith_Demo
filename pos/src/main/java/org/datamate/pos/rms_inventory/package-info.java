/**
 * RMS Inventory Module - Inventory management module.
 * <p>
 * This module manages product inventory and stock levels.
 * It listens to OrderAcceptedEvent and deducts stock accordingly.
 * It publishes InventoryUpdatedEvent when stock changes.
 * <p>
 * Module follows hexagonal architecture with clear separation of concerns.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Inventory Module",
        allowedDependencies = {"shared_kernal"}
)
package org.datamate.pos.rms_inventory;
