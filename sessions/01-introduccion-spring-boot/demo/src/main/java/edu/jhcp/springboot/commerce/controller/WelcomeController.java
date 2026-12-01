package edu.jhcp.springboot.commerce.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


// @RestController: indica que esta clase atenderá solicitudes web y devolverá datos.
@RestController
public class WelcomeController {
    private static final Logger logger = LoggerFactory.getLogger(WelcomeController.class);

    // @GetMapping: relaciona una dirección HTTP GET con un método Java.
    @GetMapping("/api/welcome")// el getMapping indica que este método se ejecutará cuando se haga una solicitud GET a la ruta /api/welcome
    public Map<String,String> welcome() {
        // Map<String, String>: representa los datos que Spring convertirá automáticamente en JSON
        // mediante su infraestructura web.
        System.out.println( "WelcomeController.welcome()");
        return Map.of("message", "Bienvenido a nuestra tienda",
            "application", "Commerce API",
            "status", "running");
    }

    // Lab 1 — Información de la tienda · GET /api/store
    @GetMapping("/api/store")
    public Map<String, String> store() {// map<string, string> es un tipo de dato que representa un conjunto de pares clave-valor, donde tanto la clave como el valor son cadenas de texto.
        logger.info("Ingreso al método store");// el logger es un objeto que permite registrar mensajes de log en la consola o en un archivo, según la configuración de la aplicación. En este caso, se registra un mensaje de nivel INFO indicando que se ha ingresado al método store. y el .info es un método que recibe un mensaje de texto y lo registra en el log con el nivel INFO.
        return Map.of("name", "Tienda Ciel",
            "description", "Vendemos productos de tecnología: computadores, celulares y accesorios",
            "city", "Cúcuta");
    }

    // Lab 2 — Datos de contacto  · GET /api/contact
    @GetMapping("/api/contact")
    public Map<String, String> contact() {
        logger.info("Ingreso al método contact");
        return Map.of("email", "contacto@example.com",
            "phone", "+57 300 123 4567",
            "address", "Calle 10 # 5-20, Centro, Cúcuta");
    }

    // Lab 3 — Horarios de atención · GET /api/schedule
    @GetMapping("/api/schedule")
    public Map<String, String> schedule() {
        logger.info("Ingreso al método schedule");
        return Map.of("days", "Lunes a sábado",
            "openingTime", "08:00",
            "closingTime", "18:00");
    }

    // Lab 4 — Producto destacado (Intermedio) · GET /api/product
    @GetMapping("/api/product")
    public Map<String, Object> product() {
        logger.info("Ingreso al método product");
        return Map.of("id", 1,
            "name", "Teclado mecánico",
            "price", new BigDecimal("189900.50"),
            "available", true);
    }

    // Lab 5 — Catálogo de productos (Intermedio) · GET /api/catalog
    // Nota: el primer producto repite los datos del Lab 4; si cambia uno, hay que cambiar ambos.
    @GetMapping("/api/catalog")
    public List<Map<String, Object>> catalog() {
        logger.info("Ingreso al método catalog");
        Map<String, Object> teclado = Map.of("id", 1,
            "name", "Teclado mecánico",
            "price", new BigDecimal("189900.50"),
            "available", true);

        return List.of(
            teclado,
            Map.of("id", 2,
                "name", "Mouse inalámbrico",
                "price", new BigDecimal("45000.00"),
                "available", true),
            Map.of("id", 3,
                "name", "Monitor 24 pulgadas",
                "price", new BigDecimal("650000.00"),
                "available", false)
        );
    }

}
