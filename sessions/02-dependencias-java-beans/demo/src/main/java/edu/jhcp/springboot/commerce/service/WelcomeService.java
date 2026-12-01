package edu.jhcp.springboot.commerce.service;

import org.springframework.stereotype.Service;

import java.util.Map;

// @Service especializa @Component: el escaneo registra esta clase como bean de servicio.
// No necesita un constructor explícito porque aún no tiene colaboradores.
@Service
public class WelcomeService {

    public Map<String, String> getWelcome() {
        // El servicio prepara los datos. Spring MVC convierte este mapa a JSON al responder.
        return Map.of(
                "application", "Commerce API",
                "message", "[Serivce] Bienvenido a nuestra tienda",
                "status", "running"
        );
    }
}
