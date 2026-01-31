package org.datamate.pos.rms_analytics.infrastructure.persistence;

import org.datamate.pos.rms_analytics.domain.model.OrderMetrics;
import org.springframework.stereotype.Component;

@Component
public class MetricsMapper {

    public OrderMetricsJpaEntity toJpaEntity(OrderMetrics metrics) {
        return new OrderMetricsJpaEntity(
                metrics.getId(),
                metrics.getDate(),
                metrics.getTotalOrders(),
                metrics.getTotalRevenue(),
                metrics.getTotalItemsSold(),
                metrics.getLastUpdated()
        );
    }

    public OrderMetrics toDomainModel(OrderMetricsJpaEntity entity) {
        return OrderMetrics.reconstitute(
                entity.getId(),
                entity.getDate(),
                entity.getTotalOrders(),
                entity.getTotalRevenue(),
                entity.getTotalItemsSold(),
                entity.getLastUpdated()
        );
    }
}
