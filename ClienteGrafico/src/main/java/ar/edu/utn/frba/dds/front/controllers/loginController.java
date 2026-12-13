package ar.edu.utn.frba.dds.front.controllers;

import lombok.extern.slf4j.Slf4j;

import ar.edu.utn.frba.dds.front.Exceptions.DuplicateUserException;
import ar.edu.utn.frba.dds.front.Exceptions.ValidationException;
import ar.edu.utn.frba.dds.front.models.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.front.models.dto.LoginDTO;
import ar.edu.utn.frba.dds.front.models.dto.UsuarioDTO;
import ar.edu.utn.frba.dds.front.services.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@Controller
@RequestMapping("/login")
@RequiredArgsConstructor
public class loginController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String login(Model model){
        model.addAttribute("titulo", "Login");
        model.addAttribute("loginDTO", new LoginDTO());
        return "registro/inicioSesion";
    }

    @PostMapping
    public String login(@ModelAttribute("loginDTO") LoginDTO loginDTO,
                        BindingResult bindingResult,
                        Model model,
                        RedirectAttributes redirectAttributes){
        log.debug("LoginDTO: " + loginDTO.getUsername());
        try {
            AuthResponseDTO usuarioLogueado = usuarioService.login(loginDTO);
            redirectAttributes.addFlashAttribute("nombreUsuario", loginDTO.getUsername());
            return "redirect:/home";
        }
        catch (ValidationException e) {
            convertirValidationExceptionABindingResult(e, bindingResult);
            model.addAttribute("titulo", "Crear Nuevo Usuario");
            return "redirect:/";
        }
    }

    private void convertirValidationExceptionABindingResult(ValidationException e, BindingResult bindingResult) {
        if(e.hasFieldErrors()) {
            e.getFieldErrors().forEach((field, error) -> bindingResult.rejectValue(field, "error." + field, error));
        }
    }
}
