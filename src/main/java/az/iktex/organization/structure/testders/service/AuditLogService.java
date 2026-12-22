package az.iktex.organization.structure.testders.service;

import az.iktex.organization.structure.testders.entity.AuditLog;
import az.iktex.organization.structure.testders.enums.AuditStatus;
import az.iktex.organization.structure.testders.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuditLogService {

    private static final int MAX_MESSAGE = 500;

    private final AuditLogRepository auditLogRepository;

    // REQUIRES_NEW: əsas tranzaksiya rollback olsa da, audit sətri qalmalıdır
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String action, String entityName, Long entityId, AuditStatus status, String message) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setEntityName(entityName);
        auditLog.setEntityId(entityId);
        auditLog.setStatus(status);
        auditLog.setMessage(cut(message));
        auditLogRepository.save(auditLog);
    }

    // message sütunu 500 simvoldur, baza xətalarının mətni daha uzun ola bilər
    private String cut(String message) {
        return message == null || message.length() <= MAX_MESSAGE ? message : message.substring(0, MAX_MESSAGE);
    }
}
