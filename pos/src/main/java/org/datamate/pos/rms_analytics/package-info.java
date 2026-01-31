/**
 * RMS Analytics Module - Analytics and metrics tracking module.
 * <p>
 * This module tracks order metrics and analytics.
 * Demonstrates event multicasting by consuming the same events as other modules.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Analytics Module",
        allowedDependencies = {"shared_kernal"}
)
package org.datamate.pos.rms_analytics;
