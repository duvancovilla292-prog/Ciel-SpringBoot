package edu.jhcp.springboot.commerce.repository;

import edu.jhcp.springboot.commerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// Spring Data crea la implementación y la registra como bean.
// Product es la entidad; Long es el tipo de su identificador.
public interface ProductRepository extends JpaRepository<Product, Long> {

    // category.id es una propiedad anidada. El guion bajo separa ambos niveles.
    List<Product> findByCategory_IdOrderByIdAsc(Long categoryId);
}
