package org.datamate.pos.rms_analytics.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * OrderMetrics Aggregate Root - tracks order analytics and metrics.
 */
public class OrderMetrics {

    private final UUID id;
    private final LocalDate date;
    private int totalOrders;
    private BigDecimal totalRevenue;
    private int totalItemsSold;
    private Instant lastUpdated;

    private OrderMetrics(UUID id, LocalDate date) {
        this.id = id;
        this.date = date;
        this.totalOrders = 0;
        this.totalRevenue = BigDecimal.ZERO;
        this.totalItemsSold = 0;
        this.lastUpdated = Instant.now();
    }

    public static OrderMetrics create(LocalDate date) {
        return new OrderMetrics(UUID.randomUUID(), date);
    }

    public static OrderMetrics reconstitute(UUID id, LocalDate date, int totalOrders,
                                           BigDecimal totalRevenue, int totalItemsSold, Instant lastUpdated) {
        OrderMetrics metrics = new OrderMetrics(id, date);
        metrics.totalOrders = totalOrders;
        metrics.totalRevenue = totalRevenue;
        metrics.totalItemsSold = totalItemsSold;
        metrics.lastUpdated = lastUpdated;
        return metrics;
    }

    public void recordOrder(BigDecimal orderAmount, int itemCount) {
        this.totalOrders++;
        this.totalRevenue = this.totalRevenue.add(orderAmount);
        this.totalItemsSold += itemCount;
        this.lastUpdated = Instant.now();
    }

    public BigDecimal getAverageOrderValue() {
        if (totalOrders == 0) {
            return BigDecimal.ZERO;
        }
        return totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, java.math.RoundingMode.HALF_UP);
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public int getTotalItemsSold() {
        return totalItemsSold;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }
}
