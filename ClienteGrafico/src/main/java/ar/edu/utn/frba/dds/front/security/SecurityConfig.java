package ar.edu.utn.frba.dds.front.security;


import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    @Autowired
    private final CustomAuthProvider customAuthProvider;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    "/", 
                    "/login", 
                    "/logout", 
                    "/registro/**",
                    "/public/**",
                    "/api/**"  // Si tenés APIs REST
                )
            )
            .authorizeHttpRequests(auth -> auth
                // Recursos estáticos y páginas públicas
                .requestMatchers(
                    "/css/**", "/js/**", "/images/**", "/webjars/**", "/assets/**",
                    "/", "/login", "/registro/**", "/politicas", 
                    "/colecciones/**", "/contribuyente/coleccion/**"
                ).permitAll()
                
                // Endpoints públicos
                .requestMatchers("/public/**").permitAll()
                .requestMatchers("/contribuyente/solicitarEliminacion/**").permitAll()
                
                // Rutas de administrador
                .requestMatchers("/admin", "/admin/**", "/admin/eliminar/**", "/actividad")
                    .hasRole("ADMINISTRADOR")
                
                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .authenticationProvider(customAuthProvider);

        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // ACTUALIZAR URLs para producción
                registry.addMapping("/public/**")
                        .allowedOrigins(
                            "http://localhost:8085",
                            "https://front-19-ma-ma.dds.apps.disilab.ar"  // URL del front en producción
                        )
                        .allowedMethods("POST", "GET", "PUT", "DELETE")
                        .allowCredentials(true);
                        
                registry.addMapping("/admin/**")
                        .allowedOrigins(
                            "http://localhost:8085",
                            "https://front-19-ma-ma.dds.apps.disilab.ar"
                        )
                        .allowedMethods("POST", "GET", "PUT", "DELETE")
                        .allowCredentials(true);
            }
        };
    }
}