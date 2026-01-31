package org.datamate.pos.rms_notification.application.port.out;

import org.datamate.pos.rms_notification.domain.model.Notification;

import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {
    Notification save(Notification notification);
    Optional<Notification> findById(UUID id);
}
