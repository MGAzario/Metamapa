package ar.edu.utn.frba.dds.filters;

import ar.edu.utn.frba.dds.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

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
        String path = request.getServletPath();

        // Permitir rutas públicas sin JWT
        if ("/estatica/hechos".equals(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Obtener header Authorization
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtUtil.getClaims(token);
                String username = claims.getSubject();
                String rol = claims.get("rol", String.class);

                var authorities = Collections.singletonList(
                        new SimpleGrantedAuthority("ROLE_" + rol)
                );

                var auth = new UsernamePasswordAuthenticationToken(username, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido o expirado");
                return;
            }
        } else {
            // No hay token para rutas protegidas → 401
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Se requiere autenticación");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
