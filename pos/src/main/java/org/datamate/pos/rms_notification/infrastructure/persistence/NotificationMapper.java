package org.datamate.pos.rms_notification.infrastructure.persistence;

import org.datamate.pos.rms_notification.domain.model.*;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationJpaEntity toJpaEntity(Notification notification) {
        return new NotificationJpaEntity(
                notification.getId(),
                NotificationJpaEntity.NotificationTypeJpa.valueOf(notification.getType().name()),
                notification.getTitle(),
                notification.getMessage(),
                notification.getRecipient(),
                NotificationJpaEntity.NotificationStatusJpa.valueOf(notification.getStatus().name()),
                notification.getCreatedAt(),
                notification.getSentAt()
        );
    }

    public Notification toDomainModel(NotificationJpaEntity entity) {
        return Notification.reconstitute(
                entity.getId(),
                NotificationType.valueOf(entity.getType().name()),
                entity.getTitle(),
                entity.getMessage(),
                entity.getRecipient(),
                NotificationStatus.valueOf(entity.getStatus().name()),
                entity.getCreatedAt(),
                entity.getSentAt()
        );
    }
}
