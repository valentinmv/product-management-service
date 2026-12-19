package com.vmv.products.integration;

import com.vmv.products.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import com.vmv.products.repository.ProductRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository repository;

    @Test
    void shouldCreateAndPersistProduct()
            throws Exception {

        // Arrange
        String sku = "IT-" + UUID.randomUUID();

        String requestBody = """
                {
                    "sku": "%s",
                    "name": "Integration Monitor",
                    "description": "Monitor de prueba",
                    "price": 4500.00
                }
                """.formatted(sku);

        // Act & Assert
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.sku").value(sku))
                .andExpect(jsonPath("$.active").value(true));

        repository.flush();

        Product product = repository.findAll()
                .stream()
                .filter(p -> sku.equals(p.getSku()))
                .findFirst()
                .orElseThrow();

        assertNotNull(product.getId());

        assertEquals("Integration Monitor", product.getName());

        assertEquals(
                0,
                new BigDecimal("4500.00")
                        .compareTo(product.getPrice())
        );

        assertTrue(product.getActive());

        assertNotNull(product.getCreatedAt());
        assertNotNull(product.getUpdatedAt());
    }
}
