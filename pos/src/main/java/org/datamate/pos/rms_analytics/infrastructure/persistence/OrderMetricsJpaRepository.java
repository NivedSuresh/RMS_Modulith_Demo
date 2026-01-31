package org.datamate.pos.rms_analytics.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
interface OrderMetricsJpaRepository extends JpaRepository<OrderMetricsJpaEntity, UUID> {
    Optional<OrderMetricsJpaEntity> findByDate(LocalDate date);
}
