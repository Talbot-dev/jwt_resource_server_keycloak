package gludweb.auth.service;

import gludweb.auth.dto.SessionInfo;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class JwtSessionService {

    public SessionInfo extractSession(Jwt jwt, List<String> authorities) {
        return new SessionInfo(
                resolveUsername(jwt),
                jwt.getSubject(),
                jwt.getIssuer() != null ? jwt.getIssuer().toString() : "issuer-no-disponible",
                jwt.getIssuedAt(),
                jwt.getExpiresAt(),
                jwt.getAudience(),
                resolveScopes(jwt),
                resolveRealmRoles(jwt),
                authorities);
    }

    private String resolveUsername(Jwt jwt) {
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        return preferredUsername != null ? preferredUsername : jwt.getSubject();
    }

    private List<String> resolveScopes(Jwt jwt) {
        List<String> scopes = jwt.getClaimAsStringList("scope");
        if (scopes != null) {
            return scopes;
        }

        // Algunos proveedores envían "scope" como un solo string separado por espacios.
        String scopeAsText = jwt.getClaimAsString("scope");
        if (scopeAsText == null || scopeAsText.isBlank()) {
            return Collections.emptyList();
        }

        return Arrays.stream(scopeAsText.split(" "))
                .filter(scope -> !scope.isBlank())
                .toList();
    }

    private List<String> resolveRealmRoles(Jwt jwt) {
        Object realmAccessClaim = jwt.getClaim("realm_access");
        if (!(realmAccessClaim instanceof Map<?, ?> realmAccess)) {
            return Collections.emptyList();
        }

        Object rolesClaim = realmAccess.get("roles");
        if (!(rolesClaim instanceof List<?> roles)) {
            return Collections.emptyList();
        }

        return roles.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .toList();
    }
}
