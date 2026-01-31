package org.datamate.pos.rms_analytics.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "order_metrics", schema = "rms_analytics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderMetricsJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private LocalDate date;

    @Column(nullable = false)
    private int totalOrders;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalRevenue;

    @Column(nullable = false)
    private int totalItemsSold;

    @Column(nullable = false)
    private Instant lastUpdated;
}
