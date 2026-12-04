package com.deliverytech.delivery_api.config.monitoring.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.config.MeterFilter;
import org.springframework.boot.micrometer.metrics.autoconfigure.MeterRegistryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MicrometerConfig {

  @Bean
  /*
  Public class `MicrometerConfig` configures the Micrometer metrics registry.
  The `metricsCommonTags` method returns a `MeterRegistryCustomizer` that adds tags
    common to every registered metric, such as the application name, environment and version.
  */
  public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
    return registry ->
      registry.config()
      .commonTags("application", "delivery-api")
      .commonTags("environment", "production")
      .commonTags("version", "1.0.0")
      /*
      Adds a `MeterFilter` to stop collecting metrics for the Actuator endpoints.
      This avoids polluting the metrics with internal monitoring data and keeps the focus on
      application-specific metrics.
      */
      .meterFilter(MeterFilter.deny(id -> {
        String uri = id.getTag("uri");
        return uri != null && uri.startsWith("/actuator");
      }));

  }
}
