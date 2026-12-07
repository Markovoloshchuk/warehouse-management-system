
package com.wms.product.controller;

import com.wms.product.dto.ProductDto;
import com.wms.product.service.ProductService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(productController)
                .build();
    }


    @Test
    void createProduct_returns400WhenSkuIsBlank() throws Exception {
        String invalidJson = """
            {
                "sku": " ",
                "name": "Test product",
                "quantity": 10,
                "price": 19.99
            }
            """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void createProduct_returns400WhenQuantityIsNegative()
            throws Exception {

        String invalidJson = """
            {
                "sku": "SKU-001",
                "name": "Test product",
                "quantity": -5,
                "price": 19.99
            }
            """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void createProduct_returns400WhenPriceHasMoreThanTwoDecimalPlaces()
            throws Exception {

        String invalidJson = """
            {
                "sku": "SKU-001",
                "name": "Test product",
                "quantity": 10,
                "price": 19.999
            }
            """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }


    @Test
    void createProduct_returns400WhenQuantityIsMissing()
            throws Exception {

        String invalidJson = """
        {
            "sku": "SKU-001",
            "name": "Test product",
            "price": 19.99
        }
        """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }


    @Test
    void createProduct_returns400WhenPriceIsMissing()
            throws Exception {

        String invalidJson = """
        {
            "sku": "SKU-001",
            "name": "Test product",
            "quantity": 10
        }
        """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }


    @Test
    void createProduct_returns400WhenPriceIsNegative()
            throws Exception {

        String invalidJson = """
        {
            "sku": "SKU-001",
            "name": "Test product",
            "quantity": 10,
            "price": -0.01
        }
        """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }


    @Test
    void createProduct_acceptsZeroQuantityAndPrice()
            throws Exception {

        when(productService.createProduct(any(ProductDto.class)))
                .thenReturn(createProductDto(1L));

        String boundaryJson = """
        {
            "sku": "SKU-001",
            "name": "Test product",
            "quantity": 0,
            "price": 0.00
        }
        """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(boundaryJson))
                .andExpect(status().isCreated());

        verify(productService).createProduct(any(ProductDto.class));
    }

    @Test
    void updateProduct_returns400WhenNameIsBlank()
            throws Exception {

        String invalidJson = """
            {
                "sku": "SKU-001",
                "name": " ",
                "quantity": 10,
                "price": 19.99
            }
            """;

        mockMvc.perform(put("/api/products/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(productService);
    }

    @Test
    void getAllProducts_returnsProductList() throws Exception {
        when(productService.getAllProducts())
                .thenReturn(List.of(createProductDto(1L)));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].sku").value("SKU-001"))
                .andExpect(jsonPath("$[0].name").value("Test product"));

        verify(productService).getAllProducts();
    }

    @Test
    void getProductById_returnsProduct() throws Exception {
        when(productService.getProductById(1L))
                .thenReturn(createProductDto(1L));

        mockMvc.perform(get("/api/products/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("SKU-001"))
                .andExpect(jsonPath("$.quantity").value(10));

        verify(productService).getProductById(1L);
    }

    @Test
    void getProductById_returns404WhenProductDoesNotExist()
            throws Exception {

        when(productService.getProductById(999L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        mockMvc.perform(get("/api/products/{id}", 999L))
                .andExpect(status().isNotFound());

        verify(productService).getProductById(999L);
    }

    @Test
    void createProduct_returns201AndCreatedProduct() throws Exception {
        when(productService.createProduct(any(ProductDto.class)))
                .thenReturn(createProductDto(1L));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("SKU-001"))
                .andExpect(jsonPath("$.name").value("Test product"));

        verify(productService).createProduct(any(ProductDto.class));
    }

    @Test
    void updateProduct_returnsUpdatedProduct() throws Exception {
        when(productService.updateProduct(
                eq(1L),
                any(ProductDto.class)
        )).thenReturn(createProductDto(1L));

        mockMvc.perform(put("/api/products/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("SKU-001"))
                .andExpect(jsonPath("$.quantity").value(10));

        verify(productService).updateProduct(
                eq(1L),
                any(ProductDto.class)
        );
    }

    @Test
    void deleteProduct_returns204() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/{id}", 1L))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(productService).deleteProduct(1L);
    }

    @Test
    void deleteProduct_returns404WhenProductDoesNotExist()
            throws Exception {

        doThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Product not found"
        )).when(productService).deleteProduct(999L);

        mockMvc.perform(delete("/api/products/{id}", 999L))
                .andExpect(status().isNotFound());

        verify(productService).deleteProduct(999L);
    }

    private ProductDto createProductDto(Long id) {
        ProductDto dto = new ProductDto();

        dto.setId(id);
        dto.setSku("SKU-001");
        dto.setName("Test product");
        dto.setDescription("Test description");
        dto.setQuantity(10);
        dto.setPrice(new BigDecimal("19.99"));

        return dto;
    }

    private String productJson() {
        return """
                {
                    "sku": "SKU-001",
                    "name": "Test product",
                    "description": "Test description",
                    "quantity": 10,
                    "price": 19.99
                }
                """;
    }
}
