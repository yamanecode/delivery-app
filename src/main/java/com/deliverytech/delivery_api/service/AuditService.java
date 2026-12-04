package com.deliverytech.delivery_api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    /*
        Class responsible for recording audit events in the delivery system.
        It uses SLF4J to log events in JSON format, including information such as
        timestamp, userId, action, resource, details, correlationId and sessionId.
        The logUserAction method is called whenever a relevant user action happens,
        allowing activities to be traced and an audit history to be kept.
    */
  private static final Logger auditLogger = LoggerFactory.getLogger("AUDIT");
  private final ObjectMapper objectMapper = new ObjectMapper();

    /*
        The public class AuditService is responsible for recording audit events
        in the delivery system.
        It uses SLF4J to log events in JSON format, including information such as
        timestamp, userId, action, resource, details, correlationId and sessionId.
        The logUserAction method is called whenever a relevant user action happens,
        allowing activities to be traced and an audit history to be kept.
    */
  public void logUserAction(
    String userId,
    String action,
    String resource,
    Object details
  ) {
    try {
        /*
        The logUserAction method records audit events in the delivery system.
        It builds an event map with information such as timestamp, userId, action,
        resource, details, correlationId and sessionId. Then it converts the map to JSON
        and records the event with the audit logger.
        */
      Map<String, Object> auditEvent = new HashMap<>();
      auditEvent.put("timestamp", LocalDateTime.now().toString());
      auditEvent.put("userId", userId);
      auditEvent.put("action", action);
      auditEvent.put("resource", resource);
      auditEvent.put("details", details);
      /*
        Using the MDC (Mapped Diagnostic Context) lets us attach context information,
        such as correlationId and sessionId, to the logs, making events easier to trace
        and analyze in the system.
      */
      auditEvent.put("correlationId", MDC.get("correlationId"));
      auditEvent.put("sessionId", MDC.get("sessionId"));

      String jsonLog = objectMapper.writeValueAsString(auditEvent);
      auditLogger.info(jsonLog);
    } catch (Exception e) {
      auditLogger.error("Error while recording audit event", e);
    }
  }

    /*
        Responsible for recording data changes in the delivery system.
        The logDataChange method is called whenever an entity in the system changes,
        allowing changes to be traced and an audit history to be kept.
        It records information such as timestamp, userId, entity, entityId, oldValue,
        newValue, operation and correlationId.
    */
  public void logDataChange(
    String userId,
    String entity,
    String entityId,
    Object oldValue,
    Object newValue,
    String operation
  ) {
    try {
      Map<String, Object> changeEvent = new HashMap<>();
      changeEvent.put("timestamp", LocalDateTime.now().toString());
      changeEvent.put("userId", userId);
      changeEvent.put("entity", entity);
      changeEvent.put("entityId", entityId);
      changeEvent.put("operation", operation);
      changeEvent.put("oldValue", oldValue);
      changeEvent.put("newValue", newValue);
      changeEvent.put("correlationId", MDC.get("correlationId"));

      String jsonLog = objectMapper.writeValueAsString(changeEvent);
      auditLogger.info(jsonLog);
    } catch (Exception e) {
      auditLogger.error("Error while recording data change", e);
    }
  }

    /*
        Responsible for recording security events in the delivery system.
        The logSecurityEvent method is called whenever a relevant security event happens,
        allowing suspicious activity to be traced and an audit history to be kept.
        It records information such as timestamp, userId, eventType, description and correlationId.
    */
  public void logSecurityEvent(
    String userId,
    String event,
    String details,
    boolean success
  ) {
    try {
      Map<String, Object> securityEvent = new HashMap<>();
      securityEvent.put("timestamp", LocalDateTime.now().toString());
      securityEvent.put("userId", userId);
      securityEvent.put("event", event);
      securityEvent.put("details", details);
      securityEvent.put("success", success);
      securityEvent.put("correlationId", MDC.get("correlationId"));
      securityEvent.put("ipAddress", MDC.get("clientIp"));
      securityEvent.put("userAgent", MDC.get("userAgent"));

      String jsonLog = objectMapper.writeValueAsString(securityEvent);
      auditLogger.info(jsonLog);
    } catch (Exception e) {
      auditLogger.error("Error while recording security event", e);
    }
  }

}
