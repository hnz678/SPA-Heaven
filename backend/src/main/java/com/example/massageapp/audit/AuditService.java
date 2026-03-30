package com.example.massageapp.audit;

import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String actor, String actionType, String targetType, String targetId, String reason, String detail) {
        AuditLog log = new AuditLog();
        log.setActor(actor);
        log.setActionType(actionType);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setReason(reason);
        log.setDetail(detail);
        auditLogRepository.save(log);
    }
}
