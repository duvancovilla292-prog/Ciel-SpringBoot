package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.WelcomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Ejemplo comparativo: preferimos constructor para dependencias obligatorias.
@RestController
public class FieldWelcomeController {

    // Spring asigna este campo después de construir el objeto.
    // new FieldWelcomeController() fuera de Spring dejaría el campo en null.
    @Autowired
    private WelcomeService welcomeService;

    @GetMapping("/api/welcome/field")
    public Map<String, String> welcome() {
        return welcomeService.getWelcome();
    }
}
