package gludweb.auth.controller;

import gludweb.auth.dto.SessionInfo;
import gludweb.auth.service.JwtSessionService;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LoginController {

    private final JwtSessionService jwtSessionService;

    public LoginController(JwtSessionService jwtSessionService) {
        this.jwtSessionService = jwtSessionService;
    }

    @GetMapping("/public/status")
    public Map<String, String> status() {
        return Map.of(
                "service", "glud_webpage_auth",
                "mode", "resource-server",
                "auth", "Bearer token");
    }

    @GetMapping("/user/me")
    @PreAuthorize("hasAnyRole('user', 'admin')")
    public SessionInfo currentUser(@AuthenticationPrincipal Jwt jwt, Authentication authentication) {
        // El JWT ya llega validado por Spring Security antes de entrar al controlador.
        return jwtSessionService.extractSession(jwt, extractAuthorities(authentication));
    }

    @GetMapping("/user/email-scope")
    @PreAuthorize("hasAuthority('SCOPE_email')")
    public Map<String, String> emailScopeEndpoint(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "message", "El token tiene el scope email.",
                "username", jwt.getClaimAsString("preferred_username"));
    }

    @GetMapping("/admin/panel")
    @PreAuthorize("hasRole('admin')")
    public Map<String, String> adminPanel(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "message", "Acceso de administrador concedido.",
                "username", jwt.getClaimAsString("preferred_username"));
    }

    private List<String> extractAuthorities(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();
    }
}
