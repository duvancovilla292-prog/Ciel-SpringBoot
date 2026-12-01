package edu.jhcp.springboot.commerce.service;

import edu.jhcp.springboot.commerce.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    @Test
    void listsAllWhenThereIsNoFilter() {
        ProductRepository repository = mock(ProductRepository.class);
        when(repository.findAll(Sort.by("id"))).thenReturn(List.of());
        assertTrue(new ProductService(repository).findProducts(null).isEmpty());
        verify(repository).findAll(Sort.by("id"));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void usesTheRelationshipQueryWhenCategoryIsProvided() {
        ProductRepository repository = mock(ProductRepository.class);
        when(repository.findByCategory_IdOrderByIdAsc(2L)).thenReturn(List.of());
        assertTrue(new ProductService(repository).findProducts(2L).isEmpty());
        verify(repository).findByCategory_IdOrderByIdAsc(2L);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void preservesAbsenceOfAProduct() {
        ProductRepository repository = mock(ProductRepository.class);
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertTrue(new ProductService(repository).findById(999L).isEmpty());
        verify(repository).findById(999L);
    }
}
