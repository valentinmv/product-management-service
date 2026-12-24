package com.vmv.products.controller;

import com.vmv.products.dto.ProductRequest;
import com.vmv.products.dto.ProductResponse;
import com.vmv.products.exception.DuplicateSkuException;
import com.vmv.products.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService service;

    @Test
    void shouldReturnCreatedWhenProductIsValid()
            throws Exception {

        // Arrange
        LocalDateTime now = LocalDateTime.now();

        ProductResponse response = new ProductResponse(
                1L,
                "LAP-001",
                "Laptop",
                "16 GB RAM",
                new BigDecimal("15000.00"),
                true,
                now,
                now
        );

        when(service.create(any(ProductRequest.class)))
                .thenReturn(response);

        String requestBody = """
                {
                    "sku": "LAP-001",
                    "name": "Laptop",
                    "description": "16 GB RAM",
                    "price": 15000.00
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("LAP-001"))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(15000.00))
                .andExpect(jsonPath("$.active").value(true));

        verify(service).create(any(ProductRequest.class));
    }


    @Test
    void shouldReturnBadRequestWhenProductIsInvalid()
            throws Exception {

        // Arrange
        String requestBody = """
            {
                "sku": "",
                "name": "",
                "description": "Producto de prueba",
                "price": -100.00
            }
            """;

        // Act & Assert
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title")
                        .value("Validation error"))
                .andExpect(jsonPath("$.errors.sku")
                        .value("SKU is required"))
                .andExpect(jsonPath("$.errors.name")
                        .value("Name is required"))
                .andExpect(jsonPath("$.errors.price")
                        .value("Price must be greater than zero"));

        verifyNoInteractions(service);
    }


    @Test
    void shouldReturnConflictWhenSkuAlreadyExists()
            throws Exception {

        // Arrange
        String requestBody = """
            {
                "sku": "LAP-001",
                "name": "Laptop",
                "description": "16 GB RAM",
                "price": 15000.00
            }
            """;

        when(service.create(any(ProductRequest.class)))
                .thenThrow(new DuplicateSkuException("LAP-001"));

        // Act & Assert
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title")
                        .value("Duplicate SKU"))
                .andExpect(jsonPath("$.detail")
                        .value("Product already exists with SKU: LAP-001"));

        verify(service).create(any(ProductRequest.class));
    }


}
