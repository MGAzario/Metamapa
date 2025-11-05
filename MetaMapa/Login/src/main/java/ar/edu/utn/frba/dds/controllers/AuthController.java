package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.dto.RefreshRequest;
import ar.edu.utn.frba.dds.dto.TokenResponse;
import ar.edu.utn.frba.dds.dto.UserRolesPermissionsDTO;
import ar.edu.utn.frba.dds.exceptions.NotFoundException;
import ar.edu.utn.frba.dds.models.entities.Rol;
import ar.edu.utn.frba.dds.models.entities.Usuario;
import ar.edu.utn.frba.dds.models.repositories.IUsuariosRepository;
import ar.edu.utn.frba.dds.services.LoginService;
import ar.edu.utn.frba.dds.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final IUsuariosRepository usuariosRepository;
    private final LoginService loginService;
    private final Logger log = LoggerFactory.getLogger(AuthController.class);

    public AuthController(JwtUtil jwtUtil, IUsuariosRepository usuariosRepository,
                          LoginService loginService) {
        this.jwtUtil = jwtUtil;
        this.usuariosRepository = usuariosRepository;
        this.loginService = loginService;
    }

    @PostMapping
    public ResponseEntity<AuthResponseDTO> loginApi(@RequestBody Map<String, String> credentials) {
        try {
            String username = credentials.get("username");
            String password = credentials.get("password");

            if (username == null || username.trim().isEmpty() ||
                    password == null || password.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Autenticar usuario
            loginService.autenticarUsuario(username, password);

            // Generar tokens
            String accessToken = loginService.generarAccessToken(username);
            String refreshToken = loginService.generarRefreshToken(username);

            AuthResponseDTO response = AuthResponseDTO.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .build();

            log.info("El usuario {} está logueado. El token generado es {}", username, accessToken);
            return ResponseEntity.ok(response);

        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            // 🔹 Usar el bean jwtUtil, no métodos estáticos
            Claims claims = jwtUtil.getClaims(request.getRefreshToken());

            if (!"refresh".equals(claims.get("type", String.class))) {
                return ResponseEntity.badRequest().build();
            }

            String username = claims.getSubject();

            // 🔹 Usar el repositorio inyectado, no de forma estática
            Usuario usuario = usuariosRepository.findByNombreUsuario(username)
                    .orElseThrow(() -> new NotFoundException("Usuario", username));

            Map<String, Object> newClaims = Map.of(
                    "id", usuario.getId(),
                    "username", usuario.getNombreUsuario(),
                    "rol", usuario.getRol().name()
            );

            String newAccessToken = jwtUtil.generarAccessToken(username, newClaims);

            TokenResponse response = new TokenResponse(newAccessToken, request.getRefreshToken());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/user/roles-permisos")
    public ResponseEntity<Rol> getUserRolesAndPermissions(@RequestBody String username) {
        try {
            Rol response = loginService.getRol(username);
            return ResponseEntity.ok(response);
        } catch (NotFoundException e) {
            log.error("Usuario no encontrado", e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error al obtener roles y permisos del usuario", e);
            return ResponseEntity.badRequest().build();
        }
    }
}
