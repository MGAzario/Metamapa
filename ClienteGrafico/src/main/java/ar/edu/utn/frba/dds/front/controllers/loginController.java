package ar.edu.utn.frba.dds.front.controllers;

import ar.edu.utn.frba.dds.front.Exceptions.DuplicateUserException;
import ar.edu.utn.frba.dds.front.Exceptions.ValidationException;
import ar.edu.utn.frba.dds.front.models.dto.AuthResponseDTO;
import ar.edu.utn.frba.dds.front.models.dto.LoginDTO;
import ar.edu.utn.frba.dds.front.models.dto.UsuarioDTO;
import ar.edu.utn.frba.dds.front.services.UsuarioService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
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

@Controller
@RequestMapping("/login")
@RequiredArgsConstructor
public class loginController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String loginForm(Model model) {
        model.addAttribute("titulo", "Login");
        model.addAttribute("loginDTO", new LoginDTO());
        return "registro/inicioSesion";
    }

    @PostMapping
    public String doLogin(@ModelAttribute("loginDTO") LoginDTO loginDTO,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes,
                          HttpServletResponse response) {
        try {
            AuthResponseDTO auth = usuarioService.login(loginDTO);
            // Suponiendo auth.getToken() devuelve el JWT
            String jwt = auth.getAccessToken();

            Cookie c = new Cookie("MM_TOKEN", jwt);
            c.setHttpOnly(true);
            c.setPath("/");                 // visible para toda la app
            c.setMaxAge(60 * 60 * 8);       // 8 horas
            // si servís por HTTPS en el cluster:
            c.setSecure(true);              // dejar true en prod
            response.addCookie(c);

            redirectAttributes.addFlashAttribute("nombreUsuario", loginDTO.getUsername());
            return "redirect:/home";
        } catch (ValidationException e) {
            convertirValidationExceptionABindingResult(e, bindingResult);
            model.addAttribute("titulo", "Crear Nuevo Usuario");
            return "redirect:/";
        }
    }

    private void convertirValidationExceptionABindingResult(ValidationException e, BindingResult bindingResult) {
        if (e.hasFieldErrors()) {
            e.getFieldErrors().forEach((field, error) ->
                    bindingResult.rejectValue(field, "error." + field, error));
        }
    }
}