package com.onetrah.audit.controller;

import com.onetrah.audit.dto.ApiResponse;
import com.onetrah.audit.dto.CertificateRequest;
import com.onetrah.audit.entity.Certificate;
import com.onetrah.audit.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit/certificate")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    @PostMapping
    public ResponseEntity<ApiResponse<Certificate>> generateCertificate(
            @Valid @RequestBody CertificateRequest request) {
        Certificate certificate = certificateService.generateCertificate(request);
        return ResponseEntity.ok(ApiResponse.success("Section 65B certificate generated successfully", certificate));
    }

    @GetMapping("/{certificateRef}")
    public ResponseEntity<ApiResponse<Certificate>> getCertificateByRef(
            @PathVariable String certificateRef) {
        return certificateService.getCertificateByRef(certificateRef)
                .map(cert -> ResponseEntity.ok(ApiResponse.success(cert)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/case/{caseReferenceId}")
    public ResponseEntity<ApiResponse<List<Certificate>>> getCertificatesByCase(
            @PathVariable String caseReferenceId) {
        List<Certificate> certificates = certificateService.getCertificatesByCase(caseReferenceId);
        return ResponseEntity.ok(ApiResponse.success(certificates));
    }
}
