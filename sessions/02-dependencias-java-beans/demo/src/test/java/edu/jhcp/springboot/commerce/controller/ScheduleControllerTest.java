package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.ScheduleService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Lab 3 — Tercera etapa: comprobar la delegación sin arrancar Spring.
class ScheduleControllerTest {

    // Colaborador de prueba con una respuesta distinta para detectar si el controller lo ignora.
    static class TestScheduleService extends ScheduleService {
        @Override
        public Map<String, String> getSchedule() {
            return Map.of(
                    "days", "Sábado",
                    "openingTime", "09:00",
                    "closingTime", "12:00"
            );
        }
    }

    @Test
    void returnsTheScheduleProvidedByItsCollaborator() {
        // En la prueba sí creamos el colaborador a mano y lo pasamos al constructor.
        ScheduleController controller = new ScheduleController(new TestScheduleService());

        assertEquals(Map.of(
                "days", "Sábado",
                "openingTime", "09:00",
                "closingTime", "12:00"
        ), controller.schedule());
    }
}
