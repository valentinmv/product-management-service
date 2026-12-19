package com.vmv.products.service;

import com.vmv.products.dto.ProductRequest;
import com.vmv.products.dto.ProductResponse;
import com.vmv.products.entity.Product;
import com.vmv.products.exception.DuplicateSkuException;
import com.vmv.products.mapper.ProductMapper;
import com.vmv.products.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @Mock
    private ProductMapper mapper;

    @InjectMocks
    private ProductService service;

    @Test
    void shouldCreateProductWhenSkuDoesNotExist(){

        //Arrange
        ProductRequest request = new ProductRequest(
                "LAP-001",
                "Laptop",
                "16 GB RAM",
                new BigDecimal("15000.00")
        );

        Product product = new Product(
                request.sku(),
                request.name(),
                request.description(),
                request.price()
        );

        LocalDateTime now = LocalDateTime.now();

        ProductResponse expected = new ProductResponse(
                1L,
                request.sku(),
                request.name(),
                request.description(),
                request.price(),
                true,
                now,
                now
        );

        when(repository.existsBySku(request.sku())).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(product);
        when(repository.save(product)).thenReturn(product);
        when(mapper.roResponse(product)).thenReturn(expected);

        //Act
        ProductResponse result = service.create(request);

        //Assert
        assertEquals(expected, result);

        verify(repository).existsBySku(request.sku());
        verify(mapper).toEntity(request);
        verify(repository).save(product);
        verify(mapper).roResponse(product);
    }


    @Test
    void shouldThrowExceptionWhenSkuAlreadyExists() {

        // Arrange
        ProductRequest request = new ProductRequest(
                "LAP-001",
                "Laptop",
                "16 GB RAM",
                new BigDecimal("15000.00")
        );

        when(repository.existsBySku(request.sku()))
                .thenReturn(true);

        // Act & Assert
        DuplicateSkuException exception = assertThrows(
                DuplicateSkuException.class,
                () -> service.create(request)
        );

        assertEquals(
                "Product already exists with SKU: LAP-001",
                exception.getMessage()
        );

        verify(repository).existsBySku(request.sku());

        verify(repository, never()).save(any(Product.class));

        verifyNoInteractions(mapper);
    }

}
