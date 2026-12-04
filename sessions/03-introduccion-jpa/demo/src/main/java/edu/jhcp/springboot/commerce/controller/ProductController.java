package edu.jhcp.springboot.commerce.controller;

import edu.jhcp.springboot.commerce.entity.Product;
import edu.jhcp.springboot.commerce.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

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
        // 404 sin cuerpo, sin manejo global todavía.
        return product.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/available")
    public List<Product> findAvailableProducts() {
        // Ruta fija: /api/products/available
        return productService.findAvailableProducts();
    }

    @GetMapping("/by-price")
    public List<Product> findProductsWithMaxPrice(@RequestParam("maxPrice") BigDecimal maxPrice) {
        // Spring convierte el parámetro HTTP a BigDecimal; @Param se usa en el repositorio.
        return productService.findProductsWithMaxPrice(maxPrice);
    }

    // Lab 1 — Buscar por nombre · GET /api/products/by-name?name=Teclado
    @GetMapping("/by-name") //GetMapping lo que hace es mapear la ruta /by-name a este método es decir que cuando se haga un GET a /api/products/by-name se ejecutará este método
    //el metodo java q se ejecuta cuando se hace un GET a /api/products/by-name es findProductsByName y recibe un parámetro name q se obtiene de la URL con @RequestParam("name") String name
    public List<Product> findProductsByName(@RequestParam("name") String name) {//el @RequestParam("name") String name indica que el parámetro name se obtiene de la URL, es decir, si se hace un GET a /api/products/by-name?name=Teclado, el valor de name será "Teclado"
        // Se retorna una lista y no un único Product porque el nombre no es único.
        // Si no hay coincidencias responde 200 con [] (no 404); sin "name" responde 400.
        return productService.findProductsByName(name);
    }

    // Lab 2 — Buscar por nombre de categoría · GET /api/products/by-category-name?name=Audio
    @GetMapping("/by-category-name")
    public List<Product> findProductsByCategoryName(@RequestParam("name") String name) {
        // @RequestParam lee "name" de la URL; en el repositorio @Param usa "categoryName".
        return productService.findProductsByCategoryName(name);
    }

    // Lab 3 — Rango de precios · GET /api/products/by-price-range?minPrice=40&maxPrice=100
    @GetMapping("/by-price-range")
    public List<Product> findProductsInPriceRange(@RequestParam("minPrice") BigDecimal minPrice,
                                                  @RequestParam("maxPrice") BigDecimal maxPrice) {
        // Ambos son obligatorios: si falta uno o no es número, Spring responde 400.
        return productService.findProductsInPriceRange(minPrice, maxPrice);
    }
}

























/*

application.properties  (conexión, al arrancar)
        ↓
            ProductController.java  (entra la petición HTTP)
        ↓
            ProductService.java     (delega)
        ↓
            ProductRepository.java  (consulta: derivada / JPQL / nativa)
        ↓
Product.java + Category.java  (mapeo a tablas)
        ↓
MySQL  →  y de vuelta hacia arriba hasta el JSON




Lab 1: GET /api/products/by-name?name=Teclado

┌─────┬─────────────────────────────────┬─────────────────────────────────┐
│  #  │          Archivo:línea          │            Qué pasa             │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 1   │ controller/ProductController.ja │ @RequestMapping("/api/products" │
│     │ va:12                           │ ) da el prefijo de la ruta      │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 2   │ controller/ProductController.ja │ @GetMapping("/by-name")         │
│     │ va:48                           │ completa la ruta                │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 3   │ controller/ProductController.ja │ @RequestParam("name") saca      │
│     │ va:49                           │ "Teclado" de la URL             │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 4   │ controller/ProductController.ja │ llama al servicio               │
│     │ va:52                           │                                 │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 5   │ service/ProductService.java:42- │ delega al repositorio           │
│     │ 43                              │                                 │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│     │ repository/ProductRepository.ja │ findByNameOrderByIdAsc: Spring  │
│ 6   │ va:34                           │ arma la consulta a partir del   │
│     │                                 │ nombre                          │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 7   │ entity/Product.java:15          │ ByName apunta a esta propiedad  │
│     │                                 │ name                            │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 8   │ MySQL                           │ ejecuta el SQL (lo ves en la    │
│     │                                 │ consola)                        │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ ↩   │ entity/Product.java → repo →    │ Hibernate arma los Product, la  │
│     │ service → controller            │ lista sube y sale en JSON       │
└─────┴─────────────────────────────────┴─────────────────────────────────┘

Lab 2: GET /api/products/by-category-name?name=Audio

┌─────┬─────────────────────────────────┬─────────────────────────────────┐
│  #  │          Archivo:línea          │            Qué pasa             │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 1   │ controller/ProductController.ja │ prefijo /api/products           │
│     │ va:12                           │                                 │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 2   │ controller/ProductController.ja │ @GetMapping("/by-category-name" │
│     │ va:56                           │ )                               │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 3   │ controller/ProductController.ja │ @RequestParam("name") saca      │
│     │ va:57                           │ "Audio"                         │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 4   │ controller/ProductController.ja │ llama al servicio               │
│     │ va:59                           │                                 │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 5   │ service/ProductService.java:47- │ delega al repositorio           │
│     │ 48                              │                                 │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 6   │ repository/ProductRepository.ja │ @Query con JPQL:                │
│     │ va:39                           │ p.category.name = :categoryName │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 7   │ repository/ProductRepository.ja │ @Param("categoryName") vincula  │
│     │ va:40                           │ el valor con :categoryName      │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│     │                                 │ @ManyToOne y                    │
│ 8   │ entity/Product.java:26-28       │ @JoinColumn("category_id"): por │
│     │                                 │  esta relación Hibernate genera │
│     │                                 │  el JOIN                        │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 9   │ entity/Category.java:14         │ aquí está el name de la         │
│     │                                 │ categoría que se compara        │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ 10  │ MySQL                           │ ejecuta el SELECT con JOIN      │
├─────┼─────────────────────────────────┼─────────────────────────────────┤
│ ↩   │ repo → service → controller     │ la lista sale en JSON con su    │
│     │                                 │ categoría                       │
└─────┴─────────────────────────────────┴─────────────────────────────────┘

Lab 3: GET /api/products/by-price-range?minPrice=40&maxPrice=100

┌─────┬───────────────────────────────────┬────────────────────────────────┐
│  #  │           Archivo:línea           │            Qué pasa            │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│ 1   │ controller/ProductController.java │ prefijo /api/products          │
│     │ :12                               │                                │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│ 2   │ controller/ProductController.java │ @GetMapping("/by-price-range") │
│     │ :63                               │                                │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│     │                                   │ dos @RequestParam: Spring      │
│ 3   │ controller/ProductController.java │ convierte el texto a           │
│     │ :64-65                            │ BigDecimal (si falla, 400 y no │
│     │                                   │  sigue)                        │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│ 4   │ controller/ProductController.java │ llama al servicio              │
│     │ :67                               │                                │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│ 5   │ service/ProductService.java:52-53 │ delega al repositorio          │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│ 6   │ repository/ProductRepository.java │ @Query con SQL nativo: tabla   │
│     │ :45-47                            │ products, >= y <=              │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│     │ repository/ProductRepository.java │ @Param("minPrice") y           │
│ 7   │ :48-49                            │ @Param("maxPrice") vinculan    │
│     │                                   │ los valores                    │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│ 8   │ MySQL                             │ ejecuta el SQL tal cual        │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│     │                                   │ Hibernate arma el Product con  │
│ 9   │ entity/Product.java:15-28         │ las columnas seleccionadas y   │
│     │                                   │ usa category_id para cargar la │
│     │                                   │  Category                      │
├─────┼───────────────────────────────────┼────────────────────────────────┤
│ ↩   │ repo → service → controller       │ la lista sale en JSON          │
└─────┴───────────────────────────────────┴────────────────────────────────┘

*/
