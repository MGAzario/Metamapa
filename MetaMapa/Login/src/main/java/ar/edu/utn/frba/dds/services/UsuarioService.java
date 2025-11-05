package ar.edu.utn.frba.dds.services;

import ar.edu.utn.frba.dds.dto.UsuarioDTO;
import ar.edu.utn.frba.dds.exceptions.DuplicateUserException;
import ar.edu.utn.frba.dds.exceptions.ValidationException;
import ar.edu.utn.frba.dds.models.entities.Rol;
import ar.edu.utn.frba.dds.models.entities.Usuario;
import ar.edu.utn.frba.dds.models.repositories.IUsuariosRepository;
import java.util.NoSuchElementException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioService {
    @Autowired
    IUsuariosRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    public UsuarioDTO crearUsuario(UsuarioDTO usuarioDTO){
        validarDatosBasicos(usuarioDTO);
        validarDuplicidadDeUsuario(usuarioDTO);

        Usuario nuevoUsuario = convertirDTOAEntity(usuarioDTO);
        usuarioRepository.save(nuevoUsuario);

        return convertirADTO(nuevoUsuario);
    }

    public Optional<Usuario> obtenerUsuario(String usuario){
        return usuarioRepository.findByNombreUsuario(usuario);
    }

  public Long obtenerIdUsuario(String usuario){
      System.out.println(usuarioRepository.findIdByNombreUsuario(usuario));

      return usuarioRepository.findIdByNombreUsuario(usuario).orElseThrow(() -> new NoSuchElementException("No existe usuario: " + usuario));
  }

    private void validarDatosBasicos(UsuarioDTO usuarioDTO) {
        ValidationException validationException = new ValidationException("Errores de validación");
        boolean tieneErrores = false;

        if (usuarioDTO.getUsuario() == null || usuarioDTO.getUsuario().trim().isEmpty()) {
            validationException.addFieldError("usuario", "El usuario es obligatorio");
            tieneErrores = true;
        }

        if (usuarioDTO.getNombre() == null || usuarioDTO.getNombre().trim().isEmpty()) {
            validationException.addFieldError("nombre", "El nombre es obligatorio");
            tieneErrores = true;
        }

        if (tieneErrores) {
            throw validationException;
        }
    }

    private void validarDuplicidadDeUsuario(UsuarioDTO usuarioDTO) {
        Optional<Usuario> usuarioExistente = usuarioRepository.findByNombreUsuario(usuarioDTO.getUsuario());
        if(usuarioExistente.isPresent()) {
            throw new DuplicateUserException(usuarioDTO.getUsuario().trim());
        }
    }

    private UsuarioDTO convertirADTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setNombre(usuario.getNombre());
        dto.setContrasenia(usuario.getContrasenia());
        dto.setUsuario(usuario.getNombre());
        dto.setMail(usuario.getNombre());
        dto.setTelefono(usuario.getTelefono());
        return dto;
    }

    private Usuario convertirDTOAEntity(UsuarioDTO usuarioDTO) {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(usuarioDTO.getUsuario().trim());
        String hash = passwordEncoder.encode(usuarioDTO.getContrasenia().trim());
        usuario.setContrasenia(hash);
        usuario.setCorreo(usuarioDTO.getMail());
        usuario.setNombre(usuarioDTO.getNombre().trim());
        usuario.setTelefono(usuarioDTO.getTelefono().trim());
        usuario.setRol(Rol.CONTRIBUYENTE);
        return usuario;
    }

}
