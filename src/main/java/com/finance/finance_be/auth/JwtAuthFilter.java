package com.finance.finance_be.auth;

import com.finance.finance_be.auth.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.micrometer.common.lang.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private static final Set<String> PUBLIC_PREFIXES = Set.of(
            "/api/auth/", "/v3/api-docs/", "/swagger-ui/", "/actuator/health"
    );

    private final JwtService jwtService;
    private final AppUserRepository userRepo;

    public JwtAuthFilter(JwtService jwtService, AppUserRepository userRepo) {
        this.jwtService = jwtService;
        this.userRepo = userRepo;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) return true;
        String uri = request.getRequestURI();
        return PUBLIC_PREFIXES.stream().anyMatch(uri::startsWith);
    }


    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse res,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(req, res);
            return;
        }

        String token = resolveBearerToken(req);
        if (token == null) {
            chain.doFilter(req, res);
            return;
        }

        try {
            Claims claims = jwtService.parse(token).getBody();

            Long userId = Long.valueOf(claims.getSubject());
            var enabled = userRepo.findEnabledFlagById(userId)
                    .orElse(false);

            if (!enabled) {
                log.debug("User {} disabled or not found", userId);
                chain.doFilter(req, res);
                return;
            }

            UserPrincipal principal = toPrincipal(claims, userId);
            AbstractAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

        }
        catch (ExpiredJwtException ex) {
                log.debug("JWT expired: {}", ex.getMessage());
        }
        catch (JwtException | IllegalArgumentException ex) {
                log.debug("Invalid JWT: {}", ex.getMessage());
            }

        chain.doFilter(req, res);
    }

    private static UserPrincipal toPrincipal(Claims claims, Long userId) {
        String email = claims.get("email", String.class);
        String roleName = claims.get("role", String.class);
        Role role = roleName != null ? Role.valueOf(roleName) : Role.USER;
        return new UserPrincipal(userId, email, null, role, true);
    }


    private static String resolveBearerToken(HttpServletRequest req) {
        String auth = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (auth == null || auth.length() < 8) return null;
        return auth.startsWith("Bearer ") ? auth.substring(7) : null;
    }
}