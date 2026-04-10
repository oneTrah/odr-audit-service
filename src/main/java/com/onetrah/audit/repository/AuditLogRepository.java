package com.onetrah.audit.repository;

import com.onetrah.audit.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // Paginated queries
    Page<AuditLog> findAllByOrderByTimestampIstDesc(Pageable pageable);

    Page<AuditLog> findByEventCategoryOrderByTimestampIstDesc(String eventCategory, Pageable pageable);

    Page<AuditLog> findBySourceServiceOrderByTimestampIstDesc(String sourceService, Pageable pageable);

    Page<AuditLog> findByCaseReferenceIdOrderByTimestampIstDesc(String caseReferenceId, Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE " +
           "(:eventCategory IS NULL OR a.eventCategory = :eventCategory) AND " +
           "(:sourceService IS NULL OR a.sourceService = :sourceService) AND " +
           "(:caseReferenceId IS NULL OR a.caseReferenceId = :caseReferenceId) AND " +
           "(:search IS NULL OR LOWER(CAST(a.description AS string)) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) " +
           "OR LOWER(COALESCE(CAST(a.caseReferenceId AS string), '')) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))) " +
           "ORDER BY a.timestampIst DESC")
    Page<AuditLog> findWithFilters(
            @Param("eventCategory") String eventCategory,
            @Param("sourceService") String sourceService,
            @Param("caseReferenceId") String caseReferenceId,
            @Param("search") String search,
            Pageable pageable);
}
