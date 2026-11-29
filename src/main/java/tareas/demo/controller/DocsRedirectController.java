package tareas.demo.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Hidden // para que no aparezca en la documentación
public class DocsRedirectController {

    @GetMapping("/swagger-ui/index.html")
    public String redirigir() {
        return "redirect:/docs.html";
    }
}