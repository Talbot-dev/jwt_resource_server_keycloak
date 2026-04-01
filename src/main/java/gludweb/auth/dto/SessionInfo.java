package gludweb.auth.dto;

import java.time.Instant;
import java.util.List;

public record SessionInfo(
        String username,
        String subject,
        String issuer,
        Instant issuedAt,
        Instant expiresAt,
        List<String> audience,
        List<String> scopes,
        List<String> roles,
        List<String> authorities) {
}
