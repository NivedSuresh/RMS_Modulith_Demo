/**
 * RMS Notification Module - Notification management module.
 * <p>
 * This module handles notifications for various events in the system.
 * Demonstrates event multicasting by listening to multiple event types.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Notification Module",
        allowedDependencies = {"shared_kernal"}
)
package org.datamate.pos.rms_notification;
