package org.datamate.pos.rms_analytics.application.service;

import org.datamate.pos.rms_analytics.application.port.out.MetricsRepository;
import org.datamate.pos.rms_analytics.domain.model.OrderMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Application Service for metrics operations.
 */
@Service
@Transactional
public class MetricsService {

    private static final Logger log = LoggerFactory.getLogger(MetricsService.class);

    private final MetricsRepository metricsRepository;

    public MetricsService(MetricsRepository metricsRepository) {
        this.metricsRepository = metricsRepository;
    }

    public void recordOrder(LocalDate date, BigDecimal orderAmount, int itemCount) {
        OrderMetrics metrics = metricsRepository.findByDate(date)
                .orElseGet(() -> OrderMetrics.create(date));

        metrics.recordOrder(orderAmount, itemCount);

        metricsRepository.save(metrics);

        log.info("Recorded order metrics for {}: Orders={}, Revenue={}, Items={}",
                date, metrics.getTotalOrders(), metrics.getTotalRevenue(), metrics.getTotalItemsSold());
    }
}
