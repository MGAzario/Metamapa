package ar.edu.utn.frba.dds.services;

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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class LoginService {

    private final IUsuariosRepository usuariosRepository;
    private final JwtUtil jwtUtil;
    @Autowired
    private PasswordEncoder encoder;


    public LoginService(IUsuariosRepository usuariosRepository, JwtUtil jwtUtil) {
        this.usuariosRepository = usuariosRepository;
        this.jwtUtil = jwtUtil;
    }

    public Usuario autenticarUsuario(String username, String password) {
        Optional<Usuario> usuarioOpt = usuariosRepository.findByNombreUsuario(username);
        if (usuarioOpt.isEmpty()) {
            System.out.println("Usuario inválido");
            throw new NotFoundException("Usuario", username);
        }
        Usuario usuario = usuarioOpt.get();
        if (!encoder.matches(password, usuario.getContrasenia())) {
            System.out.println("Contraseña incorrecta");
            throw new NotFoundException("Usuario", username);
        }
        System.out.println("Usuario autenticado: " + usuarioOpt);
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
