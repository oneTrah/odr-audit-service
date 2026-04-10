package com.onetrah.audit.controller;

import com.onetrah.audit.dto.ApiResponse;
import com.onetrah.audit.dto.AuditEventRequest;
import com.onetrah.audit.entity.AuditLog;
import com.onetrah.audit.repository.AuditLogRepository;
import com.onetrah.audit.service.AuditService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;
    private final AuditLogRepository auditLogRepository;

    @PostMapping("/log")
    public ResponseEntity<ApiResponse<AuditLog>> logEvent(@Valid @RequestBody AuditEventRequest request) {
        AuditLog auditLog = auditService.logEvent(request);
        return ResponseEntity.ok(ApiResponse.success("Event logged successfully", auditLog));
    }

    /**
     * Paginated audit logs with optional filters.
     * Most recent first.
     *
     * Query params:
     *   page (default 0), size (default 20),
     *   category, service, caseRef, search
     */
    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<Page<AuditLog>>> getPaginatedLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String caseRef,
            @RequestParam(required = false) String search) {

        Page<AuditLog> logs = auditLogRepository.findWithFilters(
                category, service, caseRef, search,
                PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(logs));
    }

    @GetMapping("/case/{caseReferenceId}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getEventsByCase(
            @PathVariable String caseReferenceId) {
        List<AuditLog> events = auditService.getEventsByCase(caseReferenceId);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/actor/{actorId}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getEventsByActor(
            @PathVariable Long actorId) {
        List<AuditLog> events = auditService.getEventsByActor(actorId);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/service/{serviceName}")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getEventsByService(
            @PathVariable String serviceName) {
        List<AuditLog> events = auditService.getEventsByService(serviceName);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/range")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getEventsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        List<AuditLog> events = auditService.getEventsByDateRange(from, to);
        return ResponseEntity.ok(ApiResponse.success(events));
    }

    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<Boolean>> verifyChainIntegrity(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        boolean valid = auditService.verifyChainIntegrity(from, to);
        String message = valid ? "Chain integrity verified successfully" : "Chain integrity verification FAILED";
        return ResponseEntity.ok(ApiResponse.success(message, valid));
    }
}
