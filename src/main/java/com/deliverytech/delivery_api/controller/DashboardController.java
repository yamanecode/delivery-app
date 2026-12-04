package com.deliverytech.delivery_api.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes a summary of the MeterRegistry metrics for dashboard.html.
 * Counter values accumulate since the application's last start.
 */
@RestController
@RequestMapping("/dashboard/api")
public class DashboardController {

    private final MeterRegistry meterRegistry;

    public DashboardController(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @GetMapping("/metrics")
    public Map<String, Object> getMetrics() {
        Map<String, Object> metrics = new LinkedHashMap<>();

        // Orders (since the last restart)
        metrics.put("orders_total", sumCounters("delivery.orders.total"));
        metrics.put("orders_success", sumCounters("delivery.orders.success"));
        metrics.put("orders_error", sumCounters("delivery.orders.error"));
        metrics.put("total_revenue", sumCounters("delivery.revenue.total") / 100.0);

        // Performance (ms)
        metrics.put("avg_order_time", meanTimerMs("delivery.order.processing.time"));
        metrics.put("avg_database_time", meanTimerMs("delivery.database.query.time"));

        // System: sums only the heap pools
        metrics.put("memory_used", sumGauges("jvm.memory.used", "area", "heap"));
        metrics.put("memory_max", sumGauges("jvm.memory.max", "area", "heap"));
        metrics.put("cpu_usage", sumGauges("system.cpu.usage"));

        // State
        metrics.put("active_users", sumGauges("delivery.users.active"));
        metrics.put("products_in_stock", sumGauges("delivery.products.stock"));

        return metrics;
    }

    /** Sums all counters with the given name, regardless of tags. */
    private double sumCounters(String name) {
        return meterRegistry.find(name).counters().stream()
                .mapToDouble(Counter::count)
                .sum();
    }

    /** Weighted average (totalTime / count) over all timers with the name. */
    private double meanTimerMs(String name) {
        Collection<Timer> timers = meterRegistry.find(name).timers();
        long count = timers.stream().mapToLong(Timer::count).sum();
        if (count == 0) {
            return 0.0;
        }
        double totalMs = timers.stream()
                .mapToDouble(t -> t.totalTime(TimeUnit.MILLISECONDS))
                .sum();
        return totalMs / count;
    }

    /**
     * Sums the gauges with the given name and tags (key/value pairs),
     * ignoring undefined (NaN) or negative values (e.g. max = -1).
     */
    private double sumGauges(String name, String... tags) {
        return meterRegistry.find(name).tags(tags).gauges().stream()
                .mapToDouble(Gauge::value)
                .filter(v -> !Double.isNaN(v) && v >= 0)
                .sum();
    }
}
