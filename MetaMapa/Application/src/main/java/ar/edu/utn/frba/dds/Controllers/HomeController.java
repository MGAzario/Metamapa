package ar.edu.utn.frba.dds.Controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model){
        model.addAttribute("titulo", "Home");
        System.out.println("home");
        return "landing/home"; // busca en templates/landing/home.html
    }

}

