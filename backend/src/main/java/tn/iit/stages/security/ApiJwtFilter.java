package tn.iit.stages.security;

import jakarta.servlet.Filter;

/**
 * Extension point allowing {@code security/jwt/JwtAuthenticationFilter} (Issue #41, Youssef Trabelsi)
 * to plug into the {@code @Order(1)} stateless {@code /api/**} filter chain without modifying {@link SecurityConfig}.
 */
public interface ApiJwtFilter extends Filter {
}
