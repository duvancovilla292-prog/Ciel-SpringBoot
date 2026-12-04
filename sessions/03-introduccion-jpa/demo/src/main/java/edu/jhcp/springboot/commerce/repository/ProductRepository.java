package edu.jhcp.springboot.commerce.repository;

import edu.jhcp.springboot.commerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

// Spring Data crea la implementación y la registra como bean.
// Product es la entidad; Long es el tipo de su identificador.
//Spring Data JPA: Nos permite definir repositorios como ProductRepository sin escribir su implementación.
//JPA: Define el estándar de persistencia: entidades, identificadores, relaciones y operacione
//Hibernate: Implementa JPA: interpreta el mapeo de las entidades, genera SQL y reconstruye objetos con los resultados.
public interface ProductRepository extends JpaRepository<Product, Long> {

    // category.id es una propiedad anidada. El guion bajo separa ambos niveles.
    List<Product> findByCategory_IdOrderByIdAsc(Long categoryId);

    // JPQL usa el nombre de la entidad Product y sus atributos Java, no la tabla products.
    // Hibernate transforma esta consulta en SQL para MySQL.
    @Query("SELECT p FROM Product p WHERE p.available = true ORDER BY p.id")
    List<Product> findAvailableProducts();

    // SQL nativo usa tablas y columnas reales. Incluimos todas las columnas de Product.
    // @Param conecta el argumento con :maxPrice; no concatenamos valores en el SQL.
    @Query(value = "SELECT p.id, p.name, p.price, p.available, p.category_id "
            + "FROM products p WHERE p.price <= :maxPrice ORDER BY p.id", nativeQuery = true)
    List<Product> findProductsWithMaxPrice(@Param("maxPrice") BigDecimal maxPrice);

    // Lab 1 — Buscar por nombre exacto · Consulta derivada
    // Spring Data arma la consulta a partir del nombre del método: By + propiedad Java "name".
    // Retorna List porque el nombre no es único: puede haber 0, 1 o varios productos.
    //como es una consulta derivada, Spring Data genera la consulta JPQL automáticamente basada en el nombre del método.
    //se llama findByNameOrderByIdAsc porque busca por el atributo name de la entidad Product y ordena por id ascendente.  y no se llama de otra manera porque Spring Data genera la consulta automáticamente basada en el nombre del método.
    // no es q este declarando una consulta JPQL, sino q Spring Data genera la consulta automáticamente basada en el nombre del método.
    List<Product> findByNameOrderByIdAsc(String name);

    // Lab 2 — Buscar por nombre de categoría · JPQL
    // p.category.name navega la relación Product -> Category con nombres Java, no con category_id.
    // :categoryName se vincula con @Param("categoryName").
    // se coloca @Query para indicar que es una consulta JPQL personalizada, ya que no es una consulta derivada.
    // en la consulta se coloca :categoryName para indicar que es un parámetro que se va a pasar al método, y se vincula con @Param("categoryName") para indicar que el valor del parámetro se va a pasar al método.
    @Query("SELECT p FROM Product p WHERE p.category.name = :categoryName ORDER BY p.id")
    List<Product> findProductsByCategoryName(@Param("categoryName") String categoryName);

    // Lab 3 — Rango de precios · SQL nativo
    // Usa la tabla products y sus columnas reales; incluye category_id para reconstruir Product.
    // >= y <= hacen que ambos extremos sean inclusivos.
    @Query(value = "SELECT p.id, p.name, p.price, p.available, p.category_id "
            + "FROM products p WHERE p.price >= :minPrice AND p.price <= :maxPrice ORDER BY p.id",
            nativeQuery = true)
    List<Product> findProductsInPriceRange(@Param("minPrice") BigDecimal minPrice,
                                           @Param("maxPrice") BigDecimal maxPrice);
}

/*
 http://localhost:8081/api/products/by-name?name=Teclado
 http://localhost:8081/api/products/by-category-name?name=Audio
 http://localhost:8081/api/products/by-price-range?minPrice=40&maxPrice=100
*/










/*
GET http://localhost:8081/api/products/by-name?name=Teclado

Cliente (navegador / Postman)
   │  GET /api/products/by-name?name=Teclado
   ▼
① ProductController   → recibe la petición HTTP
   │  findProductsByName("Teclado")
   ▼
② ProductService      → delega (aquí iría la lógica de negocio)
   │  findByNameOrderByIdAsc("Teclado")
   ▼
③ ProductRepository   → Spring Data arma la consulta con el nombre del método
   │  JPQL: SELECT p FROM Product p WHERE p.name = ?1 ORDER BY p.id
   ▼
④ Hibernate           → traduce a SQL de MySQL
   │  SQL: select ... from products p where p.name=? order by p.id
   ▼
⑤ MySQL               → ejecuta y devuelve las filas
   │
   ▲  (regreso)
④ Hibernate convierte cada fila en un objeto Product (con su Category)
③ Repository devuelve List<Product>
② Service la retorna sin cambios
① Controller la retorna → Spring convierte la lista a JSON
   │
   ▼
Cliente recibe: 200 OK  [ { "id": 1, "name": "Teclado", ... } ]

GET http://localhost:8081/api/products/by-category-name?name=Audio

Cliente (navegador / Postman)
   │  GET /api/products/by-category-name?name=Audio
   ▼
① ProductController   → @RequestParam("name") saca "Audio" de la URL
   │  findProductsByCategoryName("Audio")
   ▼
② ProductService      → delega al repositorio
   │  findProductsByCategoryName("Audio")
   ▼
③ ProductRepository   → usa TU consulta JPQL escrita en @Query
   │  @Param("categoryName") vincula "Audio" con :categoryName
   │  JPQL: SELECT p FROM Product p WHERE p.category.name = :categoryName ORDER BY p.id
   ▼
④ Hibernate           → traduce JPQL a SQL; p.category.name se vuelve un JOIN
   │  SQL: select ... from products p join categories c on c.id = p.category_id
   │       where c.name = ? order by p.id
   ▼
⑤ MySQL               → ejecuta el JOIN y devuelve las filas
   │
   ▲  (regreso)
④ Hibernate convierte cada fila en Product con su Category
③ Repository devuelve List<Product>
② Service la retorna
① Controller la retorna → Spring la convierte a JSON
   │
   ▼
Cliente recibe: 200 OK  [ {id: 3, Audífonos...}, {id: 4, Parlante...} ]

GET http://localhost:8081/api/products/by-price-range?minPrice=40&maxPrice=100

Cliente (navegador / Postman)
   │  GET /api/products/by-price-range?minPrice=40&maxPrice=100
   ▼
① ProductController   → dos @RequestParam obligatorios
   │  Spring convierte "40" y "100" (texto) a BigDecimal
   │  si falta uno o es "abc" → 400 y no entra al método
   │  findProductsInPriceRange(40, 100)
   ▼
② ProductService      → delega al repositorio
   │  findProductsInPriceRange(40, 100)
   ▼
③ ProductRepository   → usa TU SQL real (nativeQuery = true)
   │  @Param("minPrice") y @Param("maxPrice") vinculan los valores
   │  SQL: SELECT p.id, p.name, p.price, p.available, p.category_id
   │       FROM products p WHERE p.price >= :minPrice AND p.price <= :maxPrice ORDER BY p.id
   ▼
④ Hibernate           → NO traduce: envía el SQL casi tal cual a MySQL
   ▼
⑤ MySQL               → ejecuta y devuelve las filas
   │
   ▲  (regreso)
④ Hibernate arma cada Product con las columnas seleccionadas
   │  (con category_id busca la Category para completar el objeto)
③ Repository devuelve List<Product>
② Service la retorna
① Controller la retorna → Spring la convierte a JSON
   │
   ▼
Cliente recibe: 200 OK  [ {id: 1, Teclado 89.90...}, {id: 2, Mouse 45.50...} ]

*/
