package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.ScheduleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Lab 3 — De campo a constructor · GET /api/schedule
@RestController
public class ScheduleController {

    // Primera etapa (por campo), antes de convertirlo:
    //   @Autowired
    //   private ScheduleService scheduleService;
    // Con new fuera de Spring el campo quedaba null porque nadie lo inyectaba.

    // Segunda etapa (versión final): final + constructor, la dependencia queda explícita.
    private final ScheduleService scheduleService;

    // Spring entrega el bean aquí; con un único constructor no se necesita @Autowired.
    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/api/schedule")
    public Map<String, String> schedule() {
        return scheduleService.getSchedule();
    }
}
