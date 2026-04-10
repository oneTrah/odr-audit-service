package com.onetrah.audit.repository;

import com.onetrah.audit.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Optional<AuditLog> findTopByOrderByIdDesc();

    List<AuditLog> findByCaseReferenceIdOrderByTimestampIstAsc(String caseReferenceId);

    List<AuditLog> findBySourceServiceOrderByTimestampIstDesc(String sourceService);

    List<AuditLog> findByActorIdOrderByTimestampIstDesc(Long actorId);

    List<AuditLog> findByEventTypeOrderByTimestampIstDesc(String eventType);

    List<AuditLog> findByTimestampIstBetweenOrderByIdAsc(LocalDateTime from, LocalDateTime to);

    List<AuditLog> findByCaseReferenceIdAndTimestampIstBetweenOrderByIdAsc(
            String caseReferenceId, LocalDateTime from, LocalDateTime to);
}
