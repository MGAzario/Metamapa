package ar.edu.utn.frba.dds.front.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomAuthProvider customAuthProvider;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Usa la config de CORS de abajo
            .cors(Customizer.withDefaults())

            // CSRF: ignoramos endpoints que se usan como API / formularios públicos
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/")
                .ignoringRequestMatchers("/login")
                .ignoringRequestMatchers("/logout")
                // OJO: acá tenía "/register", lo cambiamos a "/registro/**"
                .ignoringRequestMatchers("/registro/**")
                .ignoringRequestMatchers("/public/**")
                .ignoringRequestMatchers("/contribuyente/**")
                .ignoringRequestMatchers("/api/georef/**")
                .ignoringRequestMatchers("/uploads/**")
            )

            // Autorización
            .authorizeHttpRequests(auth -> auth
                // APIs públicas
                .requestMatchers("/api/georef/**").permitAll()

                // Recursos estáticos + páginas públicas
                .requestMatchers(
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/login",
                        "/registro/**",
                        "/",
                        "/politicas",
                        "/colecciones/**",
                        "/contribuyente/coleccion/**",
                        "/public/**"
                ).permitAll()

                // Endpoints de contribuyente públicos (si realmente querés que se accedan sin login)
                .requestMatchers("/contribuyente/cargarHechos", "/contribuyente/cargar").permitAll()
                .requestMatchers("/contribuyente/solicitarEliminacion/**").permitAll()

                // Admin solo para rol ADMINISTRADOR
                .requestMatchers("/admin","/admin/**","/admin/eliminar/**","/actividad")
                    .hasRole("ADMINISTRADOR")

                // Por si acaso, GET/POST sobre /public/**
                .requestMatchers(HttpMethod.GET, "/public/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/public/**").permitAll()

                // Subidas públicas
                .requestMatchers("/uploads/**").permitAll()

                // Lo que no matchea nada de lo anterior requiere estar autenticado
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
                registry.addMapping("/**")
                        .allowedOriginPatterns("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
