package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.WelcomeService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WelcomeControllerTest {

    @Test
    void delegatesToTheCollaboratorPassedToItsConstructor() {
        // Sin arrancar Spring podemos entregar un colaborador de prueba.
        WelcomeService service = new WelcomeService() {
            @Override
            public Map<String, String> getWelcome() {
                return Map.of("message", "Respuesta del colaborador de prueba");
            }
        };
        WelcomeController controller = new WelcomeController(service);

        // Detecta si el controller ignora el servicio o vuelve a construir los datos por su cuenta.
        assertEquals(Map.of("message", "Respuesta del colaborador de prueba"), controller.welcome());
    }
}
