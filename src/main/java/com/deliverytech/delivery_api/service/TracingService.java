package com.deliverytech.delivery_api.service;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.springframework.stereotype.Service;

@Service 
public class TracingService {
    
        private final Tracer tracer;

    public TracingService(Tracer tracer) {
        this.tracer = tracer;
    }

    public void processOrderWithTracing(String orderId) {
        Span span = tracer.nextSpan()
            .name("process-order")
            .tag("order.id", orderId)
            .start();

        // In Micrometer Tracing we use withSpan(span) instead of withSpanInScope
        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
            validateOrderWithSpan(orderId);
            calculateShippingWithSpan(orderId);
            processPaymentWithSpan(orderId);
        } finally {
            span.end();
        }
    }

    private void validateOrderWithSpan(String orderId) {
        Span span = tracer.nextSpan()
            .name("validate-order")
            .tag("order.id", orderId)
            .start();

        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
            Thread.sleep(50);
            span.tag("validation.result", "success");
        } catch (Exception e) {
            span.tag("error", e.getMessage());
        } finally {
            span.end();
        }
    }

    private void calculateShippingWithSpan(String orderId) {
        Span span = tracer.nextSpan()
            .name("calculate-shipping")
            .tag("order.id", orderId)
            .start();

        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
            Thread.sleep(30);
            span.tag("shipping.value", "15.50");
        } catch (Exception e) {
            span.tag("error", e.getMessage());
        } finally {
            span.end();
        }
    }

    private void processPaymentWithSpan(String orderId) {
        Span span = tracer.nextSpan()
            .name("process-payment")
            .tag("order.id", orderId)
            .start();

        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
            Thread.sleep(100);
            span.tag("payment.status", "approved");
        } catch (Exception e) {
            span.tag("error", e.getMessage());
        } finally {
            span.end();
        }
    }
}
