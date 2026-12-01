package edu.jhcp.springboot.commerce.service;

import org.springframework.stereotype.Service;

import java.util.Map;

// Lab 1 — Información de la tienda por constructor
// @Service: el escaneo de Spring registra esta clase como bean.
@Service
public class StoreService {

    public Map<String, String> getStore() {
        // El servicio prepara los datos; Spring MVC convierte el mapa a JSON.
        return Map.of(
                "name", "Commerce API Store",
                "description", "Tienda de accesorios de tecnología",
                "city", "Bucaramanga"
        );
    }
}
