package tn.iit.stages.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Bootstrap Spring Security configuration for Issue #1.
 *
 * <p>Permits health, OpenAPI documentation, and static/root endpoints during early Sprint 1 setup.
 * Issue #40 will replace this with the full dual {@code SecurityFilterChain}
 * ({@code @Order(1)} stateless JWT on {@code /api/**} + {@code @Order(2)} stateful SSR with CSRF),
 * {@code BCryptPasswordEncoder}, {@code UserDetailsService}, and RBAC rules.</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain bootstrapSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/api/health",
                                "/actuator/health",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                );
        return http.build();
    }
}
