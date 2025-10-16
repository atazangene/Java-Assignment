package com.barnabus.mesh.policyaudit.audit;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class HashChainService {
    public String nextHash(String prevHash, String payload) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            if (prevHash != null) md.update(prevHash.getBytes(StandardCharsets.UTF_8));
            md.update(payload.getBytes(StandardCharsets.UTF_8));
            byte[] d = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}


