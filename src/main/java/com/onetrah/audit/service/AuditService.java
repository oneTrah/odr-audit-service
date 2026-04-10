package com.onetrah.audit.service;

import com.onetrah.audit.dto.AuditEventRequest;
import com.onetrah.audit.entity.AuditLog;
import com.onetrah.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final HashService hashService;

    @Transactional
    public AuditLog logEvent(AuditEventRequest request) {
        // 1. Generate event reference
        String eventRef = "AUD-" + UUID.randomUUID().toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();

        // 2. Get previous hash
        String previousHash = auditLogRepository.findTopByOrderByIdDesc()
                .map(AuditLog::getCurrentHash)
                .orElse("GENESIS");

        // 3. Set timestamp in IST
        LocalDateTime timestampIst = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));

        // 4. Build entity with all fields
        AuditLog auditLog = AuditLog.builder()
                .eventRef(eventRef)
                .previousHash(previousHash)
                .eventType(request.getEventType())
                .eventCategory(request.getEventCategory())
                .sourceService(request.getSourceService())
                .actorId(request.getActorId())
                .actorEmail(request.getActorEmail())
                .actorRole(request.getActorRole())
                .actorIp(request.getActorIp())
                .resourceType(request.getResourceType())
                .resourceId(request.getResourceId())
                .caseReferenceId(request.getCaseReferenceId())
                .description(request.getDescription())
                .metadata(request.getMetadata())
                .timestampIst(timestampIst)
                .build();

        // 5. Compute current hash (without id, since it's auto-generated)
        String currentHash = hashService.computeHash(auditLog);
        auditLog.setCurrentHash(currentHash);

        // 6. Save (single insert, no update needed)
        return auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getEventsByCase(String caseReferenceId) {
        return auditLogRepository.findByCaseReferenceIdOrderByTimestampIstAsc(caseReferenceId);
    }

    public List<AuditLog> getEventsByActor(Long actorId) {
        return auditLogRepository.findByActorIdOrderByTimestampIstDesc(actorId);
    }

    public List<AuditLog> getEventsByService(String sourceService) {
        return auditLogRepository.findBySourceServiceOrderByTimestampIstDesc(sourceService);
    }

    public List<AuditLog> getEventsByDateRange(LocalDateTime from, LocalDateTime to) {
        return auditLogRepository.findByTimestampIstBetweenOrderByIdAsc(from, to);
    }

    public boolean verifyChainIntegrity(LocalDateTime from, LocalDateTime to) {
        List<AuditLog> entries = auditLogRepository.findByTimestampIstBetweenOrderByIdAsc(from, to);
        return hashService.verifyChain(entries);
    }
}
