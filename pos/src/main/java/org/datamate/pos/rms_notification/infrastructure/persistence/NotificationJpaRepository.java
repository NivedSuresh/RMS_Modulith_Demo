package org.datamate.pos.rms_notification.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {
}
