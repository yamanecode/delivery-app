package com.deliverytech.delivery_api.config.monitoring.audit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Adds a Correlation ID per request (X-Correlation-ID header) and context
 * data to the MDC to enrich the logs. Does not create an HTTP session.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";

    private static final String KEY_CORRELATION_ID = "correlationId";
    private static final String KEY_CLIENT_IP = "clientIp";
    private static final String KEY_USER_AGENT = "userAgent";
    private static final String KEY_REQUEST_URI = "requestUri";
    private static final String KEY_HTTP_METHOD = "httpMethod";

    private static final List<String> MDC_KEYS = List.of(
        KEY_CORRELATION_ID, KEY_CLIENT_IP, KEY_USER_AGENT, KEY_REQUEST_URI, KEY_HTTP_METHOD
    );

    // Only accepts simple IDs, preventing log injection through the header
    private static final Pattern VALID_ID = Pattern.compile("^[A-Za-z0-9-]{1,64}$");
    private static final int MAX_USER_AGENT_LENGTH = 200;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        String correlationId = resolveCorrelationId(request.getHeader(CORRELATION_ID_HEADER));
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        try {
            MDC.put(KEY_CORRELATION_ID, correlationId);
            MDC.put(KEY_CLIENT_IP, request.getRemoteAddr());
            MDC.put(KEY_USER_AGENT, sanitize(request.getHeader("User-Agent")));
            MDC.put(KEY_REQUEST_URI, request.getRequestURI());
            MDC.put(KEY_HTTP_METHOD, request.getMethod());

            chain.doFilter(request, response); // passes the request along
        } finally {
            // Removes only this filter's keys, keeping traceId/spanId from tracing
            MDC_KEYS.forEach(MDC::remove);
        }
    }

    private String resolveCorrelationId(String header) {
        if (header != null && VALID_ID.matcher(header).matches()) {
            return header;
        }
        return UUID.randomUUID().toString();
    }

    
    /** Removes line breaks and limits the length to prevent log injection. */
    private String sanitize(String value) {
        if (value == null) {
            return "-";
        }
        String clean = value.replaceAll("[\\r\\n\\t]", "_");
        return clean.length() > MAX_USER_AGENT_LENGTH
            ? clean.substring(0, MAX_USER_AGENT_LENGTH)
            : clean;
    }
}
