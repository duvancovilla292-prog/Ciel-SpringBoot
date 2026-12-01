package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.WelcomeService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SetterWelcomeControllerTest {

    @Test
    void usesTheCollaboratorProvidedThroughTheSetter() {
        WelcomeService service = new WelcomeService() {
            @Override
            public Map<String, String> getWelcome() {
                return Map.of("message", "Colaborador entregado por setter");
            }
        };
        SetterWelcomeController controller = new SetterWelcomeController();

        // Fuera de Spring, el test debe invocar el setter explícitamente.
        controller.setWelcomeService(service);

        assertEquals(Map.of("message", "Colaborador entregado por setter"), controller.welcome());
    }
}
