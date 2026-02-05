package com.taskflow.taskflow.service;

import com.taskflow.taskflow.domain.AuditLog;
import com.taskflow.taskflow.repositories.AuditLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AuditLogService {
    
    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);
    
    private final AuditLogRepository auditLogRepository;
    
    // Optional dependency for debugging
    private Logger optionalLogger;
    
    // Constructor injection for required dependency
    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }
    
    // Setter injection example (for optional dependencies)
    // NOT RECOMMENDED for required dependencies - use constructor instead
    @Autowired(required = false)
    public void setOptionalLogger(Logger logger) {
        this.optionalLogger = logger;
        if (logger != null) {
            log.info("Optional logger configured for AuditLogService");
        }
    }
    
    @Async("auditLogExecutor")
    public void logEvent(AuditLog.EventType eventType, String message) {
        AuditLog auditLog = new AuditLog();
        auditLog.setEventType(eventType);
        auditLog.setMessage(message);
        auditLog.setCreatedAt(Instant.now());
        auditLog.setThreadName(Thread.currentThread().getName());

        auditLogRepository.save(auditLog);

        log.info("Audit logged: {} on thread: {}", eventType, Thread.currentThread().getName());
    }
}
