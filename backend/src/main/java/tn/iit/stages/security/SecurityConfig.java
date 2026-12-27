package tn.iit.stages.security;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

/**
 * Dual {@link SecurityFilterChain} Spring Security 6 configuration:
 * <ul>
 *   <li>{@code @Order(1)} {@code /api/**}: Stateless REST API (Bearer JWT, CSRF disabled, CORS enabled, JSON 401/403).</li>
 *   <li>{@code @Order(2)} {@code /**}: Stateful SSR Thymeleaf (HTTP session, CSRF enabled, form login/logout, security headers).</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;
    private final ObjectProvider<ApiJwtFilter> apiJwtFilterProvider;

    public SecurityConfig(
            RestAuthenticationEntryPoint restAuthenticationEntryPoint,
            RestAccessDeniedHandler restAccessDeniedHandler,
            ObjectProvider<ApiJwtFilter> apiJwtFilterProvider) {
        this.restAuthenticationEntryPoint = restAuthenticationEntryPoint;
        this.restAccessDeniedHandler = restAccessDeniedHandler;
        this.apiJwtFilterProvider = apiJwtFilterProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(this::configureSecurityHeaders)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/health").permitAll()
                        .requestMatchers("/api/auth/me").authenticated()
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/statistiques/**").hasRole("ADMIN")
                        .requestMatchers("/api/enseignants/*/stages/**").hasAnyRole("ENSEIGNANT", "ADMIN")
                        .requestMatchers("/api/etudiants/*/stage/**").hasAnyRole("ETUDIANT", "ENSEIGNANT", "ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/api/stages/*/reunions/**",
                                "/api/stages/*/observations/**",
                                "/api/stages/*/livrables/**",
                                "/api/stages/*/etapes/**")
                                .hasAnyRole("ADMIN", "ENSEIGNANT", "ETUDIANT")
                        .requestMatchers(
                                "/api/stages/*/reunions/**",
                                "/api/stages/*/observations/**",
                                "/api/etapes/*/valider/**")
                                .hasAnyRole("ENSEIGNANT", "ADMIN")
                        .requestMatchers(
                                "/api/stages/*/livrables/**",
                                "/api/etapes/*/avancement/**")
                                .hasAnyRole("ETUDIANT", "ADMIN")
                        .requestMatchers(
                                "/api/etudiants/**",
                                "/api/enseignants/**",
                                "/api/entreprises/**",
                                "/api/stages/**")
                                .hasRole("ADMIN")
                        .anyRequest().authenticated()
                );

        apiJwtFilterProvider.ifAvailable(
                jwtFilter -> http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class));

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain ssrSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .headers(this::configureSecurityHeaders)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/error/**",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/webjars/**",
                                "/actuator/health",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**")
                                .permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/enseignant/**").hasAnyRole("ENSEIGNANT", "ADMIN")
                        .requestMatchers("/etudiant/**").hasAnyRole("ETUDIANT", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", false)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/error/403"));

        return http.build();
    }

    private void configureSecurityHeaders(HeadersConfigurer<HttpSecurity> headers) {
        headers
                .contentTypeOptions(Customizer.withDefaults())
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                .referrerPolicy(referrer -> referrer
                        .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN));
    }
}
