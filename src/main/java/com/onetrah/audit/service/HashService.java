package com.onetrah.audit.service;

import com.onetrah.audit.entity.AuditLog;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

@Service
public class HashService {

    public String computeHash(AuditLog entry) {
        String payload = String.valueOf(entry.getEventRef())
                + entry.getEventType()
                + entry.getSourceService()
                + entry.getDescription()
                + entry.getTimestampIst()
                + entry.getPreviousHash();
        return sha256(payload);
    }

    public boolean verifyChain(List<AuditLog> entries) {
        if (entries == null || entries.isEmpty()) {
            return true;
        }

        for (int i = 0; i < entries.size(); i++) {
            AuditLog entry = entries.get(i);

            // Verify the hash itself is correct
            String recomputedHash = computeHash(entry);
            if (!recomputedHash.equals(entry.getCurrentHash())) {
                return false;
            }

            // Verify chain linkage (previous_hash matches prior entry's current_hash)
            if (i > 0) {
                AuditLog previous = entries.get(i - 1);
                if (!previous.getCurrentHash().equals(entry.getPreviousHash())) {
                    return false;
                }
            }
        }

        return true;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}
