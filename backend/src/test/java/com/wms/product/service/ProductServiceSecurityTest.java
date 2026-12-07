
package com.wms.product.service;

import com.wms.product.entity.Product;
import com.wms.product.mapper.ProductMapper;
import com.wms.product.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = ProductServiceSecurityTest.TestConfig.class)
class ProductServiceSecurityTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void resetMocks() {
        reset(productRepository);
    }

    @Test
    @WithMockUser(username = "warehouse-user", roles = "USER")
    void deleteProduct_deniedForUser() {

        assertThrows(
                AccessDeniedException.class,
                () -> productService.deleteProduct(1L)
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    @WithMockUser(username = "warehouse-admin", roles = "ADMIN")
    void deleteProduct_allowedForAdmin() {

        Product product = createProduct(1L);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).findById(1L);
        verify(productRepository).delete(product);
    }

    @Test
    void deleteProduct_deniedForUnauthenticatedUser() {

        assertThrows(
                AuthenticationCredentialsNotFoundException.class,
                () -> productService.deleteProduct(1L)
        );

        verifyNoInteractions(productRepository);
    }

    private Product createProduct(Long id) {
        Product product = new Product();

        product.setId(id);
        product.setSku("SKU-001");
        product.setName("Test product");
        product.setDescription("Test description");
        product.setQuantity(10);

        return product;
    }

    @Configuration(proxyBeanMethods = false)
    @EnableMethodSecurity
    static class TestConfig {

        @Bean
        ProductRepository productRepository() {
            return mock(ProductRepository.class);
        }

        @Bean
        ProductMapper productMapper() {
            return mock(ProductMapper.class);
        }

        @Bean
        ProductService productService(
                ProductRepository productRepository,
                ProductMapper productMapper
        ) {
            return new ProductService(productRepository, productMapper);
        }
    }
}
