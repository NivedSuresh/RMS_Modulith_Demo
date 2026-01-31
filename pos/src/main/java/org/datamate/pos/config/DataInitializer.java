package org.datamate.pos.config;

import org.datamate.pos.rms_inventory.application.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Data initialization for demo purposes.
 * Seeds initial inventory data.
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner initData(InventoryService inventoryService) {
        return args -> {
            log.info("Initializing demo data...");

            try {
                // Create some initial inventory items
                inventoryService.createInventoryItem("PROD-001", "Burger", 100);
                inventoryService.createInventoryItem("PROD-002", "Pizza", 50);
                inventoryService.createInventoryItem("PROD-003", "Pasta", 75);
                inventoryService.createInventoryItem("PROD-004", "Salad", 30);
                inventoryService.createInventoryItem("PROD-005", "Soda", 200);

                log.info("Demo data initialized successfully!");
            } catch (Exception e) {
                log.warn("Demo data already exists or initialization failed: {}", e.getMessage());
            }
        };
    }
}
