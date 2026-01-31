package org.datamate.pos.rms_notification.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications", schema = "rms_notification")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationJpaEntity {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationTypeJpa type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false)
    private String recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatusJpa status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant sentAt;

    public enum NotificationTypeJpa {
        ORDER_ACCEPTED, ORDER_COMPLETED, INVENTORY_LOW_STOCK, INVENTORY_OUT_OF_STOCK, INVENTORY_REPLENISHED
    }

    public enum NotificationStatusJpa {
        PENDING, SENT, FAILED
    }
}
