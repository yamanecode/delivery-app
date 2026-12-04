package com.deliverytech.delivery_api.service;

import io.micrometer.core.instrument.MeterRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class AlertService {

  private static final Logger logger = LoggerFactory.getLogger(
    AlertService.class
  );
  private final MeterRegistry meterRegistry;

  /*
    Defines the thresholds for the alerts
    */
  private static final double ERROR_RATE_THRESHOLD = 0.05; // 5%
  private static final double RESPONSE_TIME_THRESHOLD = 1000; // 1 second
  private static final double CPU_THRESHOLD = 0.8; // 80%
  private static final double MEMORY_THRESHOLD = 0.85; // 85%

  // Creating alerts for each metric
  public AlertService(MeterRegistry meterRegistry) {
    this.meterRegistry = meterRegistry;
  }

  @Scheduled(fixedRate = 30000) // Runs every 30 seconds
  public void checkAlerts() {
    checkErrorRate();
    checkResponseTime();
    checkSystemResources();
    checkHealthStatus();
  }

  private void checkErrorRate() {
    double totalRequests = getCounterValue("delivery.orders.total");
    double errorRequests = getCounterValue("delivery.orders.error");

    if (totalRequests > 0) {
      double errorRate = errorRequests / totalRequests;

      if (errorRate > ERROR_RATE_THRESHOLD) {
        sendAlert(
          "HIGH_ERROR_RATE",
          String.format(
            "High error rate: %.2f%% (threshold: %.2f%%)",
            errorRate * 100,
            ERROR_RATE_THRESHOLD * 100
          ),
          "CRITICAL"
        );
      }
    }
  }

  private void checkResponseTime() {
    double avgResponseTime = getTimerMean(
      "delivery.order.processing.time"
    );

    if (avgResponseTime > RESPONSE_TIME_THRESHOLD) {
      sendAlert(
        "HIGH_RESPONSE_TIME",
        String.format(
          "High response time: %.2fms (threshold: %.2fms)",
          avgResponseTime,
          RESPONSE_TIME_THRESHOLD
        ),
        "WARNING"
      );
    }
  }

  private void checkSystemResources() {
    double cpuUsage = getGaugeValue("system.cpu.usage");
    double memoryUsed = getGaugeValue("jvm.memory.used");
    double memoryMax = getGaugeValue("jvm.memory.max");

    if (cpuUsage > CPU_THRESHOLD) {
      sendAlert(
        "HIGH_CPU_USAGE",
        String.format(
          "High CPU usage: %.2f%% (threshold: %.2f%%)",
          cpuUsage * 100,
          CPU_THRESHOLD * 100
        ),
        "WARNING"
      );
    }

    if (memoryMax > 0) {
      double memoryUsage = memoryUsed / memoryMax;
      if (memoryUsage > MEMORY_THRESHOLD) {
        sendAlert(
          "HIGH_MEMORY_USAGE",
          String.format(
            "High memory usage: %.2f%% (threshold: %.2f%%)",
            memoryUsage * 100,
            MEMORY_THRESHOLD * 100
          ),
          "WARNING"
        );
      }
    }
  }

  private void checkHealthStatus() {
    // Check custom health checks
    try {
      // Simulate health check
      boolean dbHealthy = checkDatabaseHealth();
      boolean externalServiceHealthy = checkExternalServiceHealth();

      if (!dbHealthy) {
        sendAlert(
          "DATABASE_DOWN",
          "Database is not responding",
          "CRITICAL"
        );
      }

      if (!externalServiceHealthy) {
        sendAlert(
          "EXTERNAL_SERVICE_DOWN",
          "External service is not available",
          "WARNING"
        );
      }
    } catch (Exception e) {
      logger.error("Error while checking health status", e);
    }
  }

  private void sendAlert(String type, String message, String severity) {
    Map<String, Object> alert = new HashMap<>();
    alert.put("timestamp", System.currentTimeMillis());
    alert.put("type", type);
    alert.put("message", message);
    alert.put("severity", severity);
    alert.put("application", "delivery-api");

    // Alert log
    logger.warn("ALERT [{}] {}: {}", severity, type, message);

    // This is where you would integrate with notification systems:
    // - Email, Slack, PagerDuty, SMS
    sendWebhookAlert(alert);
  }

  private void sendWebhookAlert(Map<String, Object> alert) {
    try {
      logger.info("Sending alert via webhook: {}", alert);
      // Webhook implementation for alerts
    } catch (Exception e) {
      logger.error("Error while sending alert via webhook", e);
    }
  }

  private boolean checkDatabaseHealth() {
    return true; // Simulated
  }

  private boolean checkExternalServiceHealth() {
    return true; // Simulated
  }

  private double getCounterValue(String name) {
    return meterRegistry.find(name).counter() != null
      ? meterRegistry.find(name).counter().count()
      : 0.0;
  }

  private double getTimerMean(String name) {
    return meterRegistry.find(name).timer() != null
      ? meterRegistry
          .find(name)
          .timer()
          .mean(java.util.concurrent.TimeUnit.MILLISECONDS)
      : 0.0;
  }

  private double getGaugeValue(String name) {
    return meterRegistry.find(name).gauge() != null
      ? meterRegistry.find(name).gauge().value()
      : 0.0;
  }

}
