package com.payment_api.payment_backend_api.securityconfig;

import com.payment_api.payment_backend_api.jwtauth.JwtAuthFilter;
import com.payment_api.payment_backend_api.jwtauth.JwtUtil;
import com.payment_api.payment_backend_api.ratelimiter.RateLimiterService;
import com.payment_api.payment_backend_api.services.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}

@Bean
public DaoAuthenticationProvider authenticationProvider(CustomUserDetailsService uds, PasswordEncoder pe) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
    provider.setUserDetailsService(uds);
    provider.setPasswordEncoder(pe);
    return provider;
}

@Bean
public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
    return cfg.getAuthenticationManager();
}

@Bean
public JwtAuthFilter jwtAuthFilter(JwtUtil jwtUtil, CustomUserDetailsService uds) {
    return new JwtAuthFilter(jwtUtil, uds);
}

@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration c = new CorsConfiguration();
    c.setAllowedOriginPatterns(List.of("*"));
    c.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
    c.setAllowedHeaders(List.of("*"));
    c.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
    s.registerCorsConfiguration("/**", c);
    return s;
}

@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                               JwtAuthFilter jwtAuthFilter,
                                               RateLimiterService rateLimiterService,
                                               ApplicationContext ctx) throws Exception {
    http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                                                   // ✅ ALLOW PUBLIC ACCESS TO WEB APP, IMAGES, AND AUTH ENDPOINTS
                                                   .requestMatchers("/", "/index.html", "/uploads/**", "/api/v1/auth/**", "/error").permitAll()
                                                   .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider(
                    ctx.getBean(CustomUserDetailsService.class),
                    passwordEncoder()))
            .addFilterBefore(buildRateLimiter(rateLimiterService), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
    
    return http.build();
}

private OncePerRequestFilter buildRateLimiter(RateLimiterService rateLimiterService) {
    return new OncePerRequestFilter() {
        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                throws ServletException, IOException {
            if ("/api/v1/auth/login".equals(request.getRequestURI())
                        && "POST".equalsIgnoreCase(request.getMethod())) {
                String ip = getClientIp(request);
                if (!rateLimiterService.consumeToken(ip)) {
                    response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    response.setContentType("application/json");
                    response.getWriter().write("{\"statusCode\":429,\"message\":\"Too many login attempts\"}");
                    return;
                }
            }
            chain.doFilter(request, response);
        }
    };
}

private String getClientIp(HttpServletRequest request) {
    String xf = request.getHeader("X-Forwarded-For");
    if (xf == null || xf.isEmpty() || "unknown".equalsIgnoreCase(xf)) return request.getRemoteAddr();
    return xf.split(",")[0].trim();
}
}