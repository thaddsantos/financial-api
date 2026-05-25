package com.financialapi.bff.config;

import com.financialapi.bff.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;

/**
 * FILTRO: JwtAuthenticationFilter
 * 
 * Intercepta TODAS las requests HTTP y valida el JWT Bearer token
 * 
 * Flujo:
 * 1. Extrae header "Authorization: Bearer <TOKEN>"
 * 2. Valida el JWT con JwtUtil
 * 3. Si es válido, establece autenticación en SecurityContext
 * 4. Si no, rechaza la request
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        try {
            // Extraer token del header
            String jwt = extractJwtFromRequest(request);

                // Si hay token, validarlo correctamente usando JwtUtil
                if (jwt != null && jwtUtil.validateToken(jwt)) {
                String username = jwtUtil.getUsernameFromToken(jwt);

                if (username != null) {
                    UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            new ArrayList<>()
                        );
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.debug("JWT validated for user: {}", username);
                }
                }
        } catch (Exception e) {
            log.error("Failed to validate JWT: {}", e.getMessage());
        }

        // Continuar con la siguiente cadena de filtros
        filterChain.doFilter(request, response);
    }

    /**
     * Extrae el token JWT del header "Authorization: Bearer <TOKEN>"
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // Remover "Bearer "
        }
        
        return null;
    }
}
