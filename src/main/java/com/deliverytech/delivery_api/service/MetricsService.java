package com.deliverytech.delivery_api.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MetricsService {
    
    /*
    This service manages the metrics of the delivery system.
    It uses Micrometer to collect and expose metrics such as counters, timers and gauges.
    */
    private final MeterRegistry meterRegistry;

    // Counters
    private final Counter processedOrders;
    private final Counter successfulOrders;
    private final Counter failedOrders;
    private final Counter totalRevenue;

    // Timers
    private final Timer orderProcessingTime;
    private final Timer databaseQueryTime;

    // Gauges
    private final AtomicInteger activeUsers = new AtomicInteger(0);
    private final AtomicLong productsInStock = new AtomicLong(1000);

    public MetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        // Initializing counters
        this.processedOrders = meterRegistry.counter("delivery.orders.total");
        this.successfulOrders = meterRegistry.counter("delivery.orders.success");
        this.failedOrders = meterRegistry.counter("delivery.orders.error");
        this.totalRevenue = meterRegistry.counter("delivery.revenue.total");

        // Initializing timers
        this.orderProcessingTime = meterRegistry.timer("delivery.order.processing.time");
        this.databaseQueryTime = meterRegistry.timer("delivery.database.query.time");

        // Initializing gauges
        /*
        Gauges are meters that represent values that can go up or down,
        such as the number of active users or the quantity of products in stock.
        */
        Gauge.builder("delivery.users.active", activeUsers, AtomicInteger::get)
                .description("Number of active users")
                .register(meterRegistry);

        Gauge.builder("delivery.products.stock", productsInStock, AtomicLong::get)
                .description("Number of products in stock")
                .register(meterRegistry);

    }

    /*
    Public methods that increment counters, start and stop timers, and update gauges.
    These methods can be called from different parts of the system to record relevant metrics.
    */
    public void incrementProcessedOrders() {
        processedOrders.increment();
    }
    public void incrementSuccessfulOrders() {
        successfulOrders.increment();
    }

    public void incrementFailedOrders() {
        failedOrders.increment();
    }

    public void addRevenue(double value) {
        totalRevenue.increment(value * 100); // Convert to cents
    }

    // Timer methods
    public Timer.Sample startOrderTimer() {
        return Timer.start(meterRegistry);
    }

    public void stopOrderTimer(Timer.Sample sample) {
        sample.stop(orderProcessingTime);
    }

    // Gauge methods
    public void setActiveUsers(int quantity) {
        activeUsers.set(quantity);
    }

    public void setProductsInStock(long quantity) {
        productsInStock.set(quantity);
    }

    public void incrementRestaurantsRegisteredSuccessfully() {
        this.meterRegistry.counter("delivery_restaurants_registered_total", "result", "success").increment();
    }
    
    public void incrementRestaurantsRegisteredWithError() {
        this.meterRegistry.counter("delivery_restaurants_registered_total", "result", "error").increment();
    }
}
