package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.entity.Product;
import edu.jhcp.springboot.commerce.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products") // Prefijo común: los métodos completan la ruta.
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> findProducts(@RequestParam(name = "categoryId", required = false) Long categoryId) {
        // GET /api/products o GET /api/products?categoryId=2. No hay body.
        return productService.findProducts(categoryId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> findById(@PathVariable("id") Long id) {
        // GET /api/products/1. ResponseEntity permite elegir el estado HTTP.
        Optional<Product> product = productService.findById(id);
        if (product.isPresent()) {
            return ResponseEntity.ok(product.get());
        }
        return ResponseEntity.notFound().build(); // 404 sin cuerpo, sin manejo global todavía.
    }
}
