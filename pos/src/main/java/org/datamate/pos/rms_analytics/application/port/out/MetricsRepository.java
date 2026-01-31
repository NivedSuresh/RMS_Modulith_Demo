package org.datamate.pos.rms_analytics.application.port.out;

import org.datamate.pos.rms_analytics.domain.model.OrderMetrics;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface MetricsRepository {
    OrderMetrics save(OrderMetrics metrics);
    Optional<OrderMetrics> findById(UUID id);
    Optional<OrderMetrics> findByDate(LocalDate date);
}
