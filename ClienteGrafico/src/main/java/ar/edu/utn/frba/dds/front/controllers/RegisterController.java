package ar.edu.utn.frba.dds.front.controllers;

import ar.edu.utn.frba.dds.front.Exceptions.DuplicateUserException;
import ar.edu.utn.frba.dds.front.Exceptions.ValidationException;
import ar.edu.utn.frba.dds.front.models.dto.UsuarioDTO;
import ar.edu.utn.frba.dds.front.services.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
@RequiredArgsConstructor
public class RegisterController {

    private static final Logger log = LoggerFactory.getLogger(RegisterController.class);
    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    public String register(Model model){
        model.addAttribute("usuario", new UsuarioDTO());
        model.addAttribute("titulo", "Registrarse");
        return "/registro/formulario-registro";
    }

    @PostMapping("/crear")
    public String crearUsuario(@ModelAttribute("usuario")UsuarioDTO usuarioDTO,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        try {
            UsuarioDTO usuarioCreado = usuarioService.crearUsuario(usuarioDTO);
            redirectAttributes.addFlashAttribute("mensaje", "Usuario creado exitosamente");
            redirectAttributes.addFlashAttribute("tipoMensaje", "success");
            return "redirect:/";
        }
        catch (DuplicateUserException ex) {
            bindingResult.rejectValue("usuario", "error.usuario", ex.getMessage());
            model.addAttribute("titulo", "Crear Nuevo Usuario");
            return "registro/formulario-registro";
        }
        catch (ValidationException e) {
            convertirValidationExceptionABindingResult(e, bindingResult);
            model.addAttribute("titulo", "Crear Nuevo Usuario");
            return "registro/formulario-registro";
        }
        catch (Exception e) {
            log.error("Error al crear usuario", e);
            model.addAttribute("error", "Error al crear el usuario: " + e.getMessage());
            model.addAttribute("titulo", "Crear Nuevo Usuario");
            return "registro/formulario-registro";
        }
    }


    private void convertirValidationExceptionABindingResult(ValidationException e, BindingResult bindingResult) {
        if(e.hasFieldErrors()) {
            e.getFieldErrors().forEach((field, error) -> bindingResult.rejectValue(field, "error." + field, error));
        }
    }
}
