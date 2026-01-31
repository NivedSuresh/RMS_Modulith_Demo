/**
 * RMS POS Module - Point of Sale system module.
 * <p>
 * This module handles order acceptance and is the entry point for the system.
 * It publishes OrderAcceptedEvent which triggers processing in other modules.
 * <p>
 * Module follows hexagonal architecture with clear separation of concerns:
 * - domain: Core business logic and aggregates
 * - application: Use cases and ports
 * - infrastructure: Technical adapters (persistence, messaging)
 * - presentation: REST API controllers
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "POS Module",
        allowedDependencies = {"shared_kernal"}
)
package org.datamate.pos.rms_pos;
