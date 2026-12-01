package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.service.ContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Lab 2 — Contacto mediante setter · GET /api/contact
@RestController
public class ContactController {

    // No es final: Spring lo asigna después de construir el controller (al inicio vale null).
    private ContactService contactService;

    // Spring primero construye el controller (constructor vacío de Java) y luego llama a este setter.
    // @Autowired va sobre el setter: pide a Spring el bean ContactService ya registrado.
    @Autowired
    public void setContactService(ContactService contactService) {
        this.contactService = contactService; // Breakpoint aquí para ver el parámetro y el atributo
    }

    // Si se creara con new y no se llamara al setter, contactService sería null
    // y contact() lanzaría NullPointerException.
    @GetMapping("/api/contact")
    public Map<String, String> contact() {
        return contactService.getContact();
    }
}
