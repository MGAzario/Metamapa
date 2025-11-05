package ar.edu.utn.frba.dds.front.services;

import ar.edu.utn.frba.dds.front.Exceptions.DuplicateUserException;
import ar.edu.utn.frba.dds.front.Exceptions.ValidationException;
import ar.edu.utn.frba.dds.front.models.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.front.models.dto.HechoDTO;
import ar.edu.utn.frba.dds.front.models.dto.LoginDTO;
import ar.edu.utn.frba.dds.front.models.dto.UsuarioDTO;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class UsuarioService {
    @Autowired
    GestionUsuariosApiService gestionUsuariosApiService;

    //TODO: EN AGREGADOR CREAR ENDPOINT /crearUsuario
    public UsuarioDTO crearUsuario(UsuarioDTO usuarioDTO) {
        validarDatosBasicos(usuarioDTO);
        validarDuplicidadDeUsuario(usuarioDTO);

        return gestionUsuariosApiService.crearUsuario(usuarioDTO);
    }

    public AuthResponseDTO login(LoginDTO loginDTO) {
        return gestionUsuariosApiService.login(loginDTO.getUsername(), loginDTO.getPassword());
    }

    private void validarDatosBasicos(UsuarioDTO usuarioDTO) {
        ValidationException validationException = new ValidationException("Errores de validación");
        boolean tieneErrores = false;

        if (usuarioDTO.getUsuario() == null || usuarioDTO.getUsuario().trim().isEmpty()) {
            validationException.addFieldError("legajo", "El legajo es obligatorio");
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
        if (gestionUsuariosApiService.existeUsuario(usuarioDTO.getUsuario().trim())) {
            throw new DuplicateUserException(usuarioDTO.getUsuario().trim());
        }
    }
}

