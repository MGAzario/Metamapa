package ar.edu.utn.frba.dds.front.security;


import lombok.RequiredArgsConstructor;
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

        private final CustomAuthProvider customAuthProvider;

        @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            http
                .csrf(csrf -> csrf
                    .ignoringRequestMatchers("/")
                    .ignoringRequestMatchers("/login")
                    .ignoringRequestMatchers("/logout")
                    .ignoringRequestMatchers("/register")
                    .ignoringRequestMatchers("/public/**")
                    .ignoringRequestMatchers("/contribuyente/**")
                    .ignoringRequestMatchers("/api/georef/**")
                        .ignoringRequestMatchers("/uploads/**")
                )
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/api/georef/**").permitAll()
                            .requestMatchers("/css/**","/js/**","/images/**","/login","/registro/**", "/","/politicas", "/colecciones/**","/contribuyente/coleccion/**","/public/**").permitAll()
                            .requestMatchers("/contribuyente/cargarHechos", "/contribuyente/cargar").permitAll()
                            .requestMatchers("/contribuyente/solicitarEliminacion/**").permitAll()
                            .requestMatchers("/admin","/admin/**","/admin/eliminar/**","/actividad").hasRole("ADMINISTRADOR")
                            .requestMatchers(org.springframework.http.HttpMethod.GET, "/public/**").permitAll()
                            .requestMatchers(org.springframework.http.HttpMethod.POST, "/public/**").permitAll()
                            .requestMatchers("/public/**").permitAll()
                            .requestMatchers("/uploads/**").permitAll()
                        .anyRequest().authenticated()
                    )
                    .formLogin(form -> form
                            .loginPage("/login")
                            .loginProcessingUrl("/login")
                            .usernameParameter("username")
                            .passwordParameter("password")
                            .defaultSuccessUrl("/", true)  // TODO lo q corresponda del login server
                            .failureUrl("/login?error=true")
                            .permitAll()
                    )
                    .logout(logout -> logout
                            .logoutUrl("/logout")         //TODO ver
                            .logoutSuccessUrl("/login?logout")
                            .permitAll()
                    )
              .authenticationProvider(customAuthProvider);

            return http.build();
        }


        @Bean
        PasswordEncoder passwordEncoder() {
            return PasswordEncoderFactories.createDelegatingPasswordEncoder(); //TODO ver tema de encoder
        }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/public/**")
                        .allowedOrigins("http://localhost:8085")
                        .allowedMethods("POST", "GET", "PUT", "DELETE")
                        .allowCredentials(true);
                registry.addMapping("/admin/**")
                        .allowedOrigins("http://localhost:8085")
                        .allowedMethods("POST", "GET", "PUT", "DELETE")
                        .allowCredentials(true);
                registry.addMapping("/api/georef/**")
                        .allowedOrigins("http://localhost:8085")
                        .allowedMethods("GET", "OPTIONS")
                        .allowCredentials(true);
            }
        };
    }
    }


