package org.datamate.pos.rms_analytics.infrastructure.persistence;

import org.datamate.pos.rms_analytics.application.port.out.MetricsRepository;
import org.datamate.pos.rms_analytics.domain.model.OrderMetrics;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Component
public class MetricsRepositoryAdapter implements MetricsRepository {

    private final OrderMetricsJpaRepository jpaRepository;
    private final MetricsMapper mapper;

    public MetricsRepositoryAdapter(OrderMetricsJpaRepository jpaRepository, MetricsMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public OrderMetrics save(OrderMetrics metrics) {
        OrderMetricsJpaEntity entity = mapper.toJpaEntity(metrics);
        OrderMetricsJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<OrderMetrics> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomainModel);
    }

    @Override
    public Optional<OrderMetrics> findByDate(LocalDate date) {
        return jpaRepository.findByDate(date).map(mapper::toDomainModel);
    }
}
