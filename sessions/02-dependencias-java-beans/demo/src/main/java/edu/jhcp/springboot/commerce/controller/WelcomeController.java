package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.WelcomeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Este componente atiende HTTP y delega la preparación de los datos en un servicio.
@RestController
public class WelcomeController {

    // final expresa que el colaborador obligatorio no cambia después de construir el objeto.
    private final WelcomeService welcomeService;

    // Spring entrega el bean aquí: no creamos el servicio con new dentro del controller.
    // Con un único constructor, @Autowired es opcional; sigue existiendo DI sin la anotación.
    public WelcomeController(WelcomeService welcomeService) {
        this.welcomeService = welcomeService;
    }

    @GetMapping("/api/welcome")
    public Map<String, String> welcome() {
        return welcomeService.getWelcome();
    }
}
