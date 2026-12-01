package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.StoreService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Lab 1 — Información de la tienda por constructor · GET /api/store
@RestController
public class StoreController {

    // final: la dependencia es obligatoria y no cambia después de construir el controller.
    private final StoreService storeService;

    // Spring crea el bean StoreService (por @Service) y lo entrega en este constructor.
    // Como es el único constructor, no hace falta @Autowired.
    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    @GetMapping("/api/store")
    public Map<String, String> store() {
        return storeService.getStore();
    }
}
