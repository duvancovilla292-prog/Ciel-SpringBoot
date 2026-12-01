package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.WelcomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Spring crea el controller
@RestController
public class SetterWelcomeController {

    // No es final: Spring lo asigna después de construir el controller.
    // El atributo inicialmente vale null
    private WelcomeService welcomeService;

    // Constructor del SetterWelcomeController
    // Spring llama al setter con el servicio y El controller queda preparado
    public SetterWelcomeController() {
        // Breakpoint 1: el objeto existe, pero welcomeService todavía es null.
    }

    // @Autowired solicita un bean ya registrado; no registra WelcomeService.
    // required=true por defecto: este colaborador sigue siendo obligatorio.
    @Autowired
    public void setWelcomeService(WelcomeService welcomeService) {
        // Breakpoint 2: Spring llama a este método antes de atender peticiones.
        this.welcomeService = welcomeService;
    }

    @GetMapping("/api/welcome/setter")
    public Map<String, String> welcome() {
        // Breakpoint 3: el colaborador ya está disponible.
        return welcomeService.getWelcome();
    }
}
