package ar.edu.utn.frba.dds.config;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.filters.JwtAuthenticationFilter;
import ar.edu.utn.frba.dds.services.LoginService;
import ar.edu.utn.frba.dds.utils.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;


@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil) {
        return new JwtAuthenticationFilter(jwtUtil);
    }


    @Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter) throws Exception {
		log.debug("=== CONFIGURANDO SECURITY ===");

    http
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        // DESACTIVAR cualquier login web / basic
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)
        .exceptionHandling(ex -> ex
            // Sin redirects, solo 401 cuando falta token
            .authenticationEntryPoint((request, response, authEx) ->
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
            )
        )
        .authorizeHttpRequests(auth -> {
            auth.requestMatchers("/auth/**").permitAll();
            auth.requestMatchers(HttpMethod.GET, "/usuario/check/**").permitAll();
            auth.requestMatchers("/usuario/crear").permitAll();
            auth.requestMatchers("/query/**").permitAll();
            auth.requestMatchers("/api/query/**").permitAll();

            auth.requestMatchers("/auth/user/roles-permisos").authenticated();
            auth.requestMatchers("/usuario/**").authenticated();
            auth.requestMatchers("/admin/**").hasRole("ADMINISTRADOR");

            auth.anyRequest().authenticated();
        })
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
}

}