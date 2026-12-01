package edu.jhcp.springboot.commerce.service;

import org.springframework.stereotype.Service;

import java.util.Map;

// Lab 2 — Contacto mediante setter
@Service
public class ContactService {

    public Map<String, String> getContact() {
        // Datos ficticios: correo con dominio example.com y teléfono como texto.
        return Map.of(
                "email", "contacto@example.com",
                "phone", "+57 000 000 0000",
                "address", "Calle Ejemplo 123, local ficticio"
        );
    }
}
