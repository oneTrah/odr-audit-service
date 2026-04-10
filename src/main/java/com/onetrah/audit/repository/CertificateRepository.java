package com.onetrah.audit.repository;

import com.onetrah.audit.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    List<Certificate> findByCaseReferenceId(String caseReferenceId);

    Optional<Certificate> findByCertificateRef(String certificateRef);
}
