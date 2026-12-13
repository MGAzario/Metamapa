package ar.edu.utn.frba.dds.filters;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        log.debug("Entrando al doFilterInternal");
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtUtil.getClaims(token);
                String username = claims.getSubject();
                String rol = claims.get("rol", String.class);
                log.debug("ROL: " + rol);
                var authorities = Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + rol)
                );

                var auth = new UsernamePasswordAuthenticationToken(username, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (Exception e) {
                log.debug("ERROR: " + e.getMessage());
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido o expirado");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
    private final AntPathMatcher matcher = new AntPathMatcher();
    private static final List<String> EXCLUDED_PATTERNS = List.of(
            "/public/**",
            "/atributos/**",
            "/estatica/**"
    );
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();              // ej: /public/atributos/cantHechos
        boolean skip = EXCLUDED_PATTERNS
                .stream()
                .anyMatch(p -> matcher.match(p, uri));
        // Log útil para ver qué pasa
        log.debug("[JWT] shouldNotFilter uri=" + uri + " -> " + skip);
        return skip;
    }
}
