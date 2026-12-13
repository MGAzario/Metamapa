package ar.edu.utn.frba.dds.services;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.dto.UserRolesPermissionsDTO;
import ar.edu.utn.frba.dds.exceptions.NotFoundException;
import ar.edu.utn.frba.dds.models.entities.Rol;
import ar.edu.utn.frba.dds.models.entities.Usuario;
import ar.edu.utn.frba.dds.models.repositories.IUsuariosRepository;
import ar.edu.utn.frba.dds.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.security.authorization.method.AuthorizeReturnObject;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class LoginService {

    private final IUsuariosRepository usuariosRepository;
    private final JwtUtil jwtUtil;

    public LoginService(IUsuariosRepository usuariosRepository, JwtUtil jwtUtil) {
        this.usuariosRepository = usuariosRepository;
        this.jwtUtil = jwtUtil;
    }

    public Usuario autenticarUsuario(String username, String password) {
        Optional<Usuario> usuarioOpt = usuariosRepository.findByNombreUsuario(username);
        log.debug("Usuario autenticado: " + usuarioOpt);
        if (usuarioOpt.isEmpty()) {
            log.debug("usuario no encontrado");
            throw new NotFoundException("Usuario", username);
        }
        Usuario usuario = usuarioOpt.get(); // Verificar la contraseña usando BCrypt
        if (!password.equals(usuario.getContrasenia())) {
            log.debug("contrasenia no valida");
            throw new NotFoundException("Usuario", username);
        }
        return usuario;
    }

    public String generarAccessToken(String username) {
        Usuario usuario = usuariosRepository.findByNombreUsuario(username)
                .orElseThrow(() -> new NotFoundException("Usuario", username));

        Map<String, Object> claims = Map.of(
                "id", usuario.getId(),
                "username", usuario.getNombreUsuario(),
                "rol", usuario.getRol().name()
        );

        return jwtUtil.generarAccessToken(username, claims);
    }

    public String generarRefreshToken(String username) {
        Usuario usuario = usuariosRepository.findByNombreUsuario(username)
                .orElseThrow(() -> new NotFoundException("Usuario", username));

        return jwtUtil.generarRefreshToken(usuario);
    }

    public Rol getRol(String username) {
        return usuariosRepository.findByNombreUsuario(username)
                .map(Usuario::getRol)
                .orElseThrow(() -> new NotFoundException("Usuario", username));
    }
}
