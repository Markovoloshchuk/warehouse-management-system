
package com.wms.security;

import com.wms.common.web.argumentresolver.CurrentUsernameArgumentResolver;
import com.wms.config.CurrentUsernameWebMvcConfig;
import com.wms.config.SecurityConfig;
import com.wms.product.entity.Product;
import com.wms.product.mapper.ProductMapper;
import com.wms.product.repository.ProductRepository;
import com.wms.product.service.ProductService;
import com.wms.admin.controller.AdminController;
import com.wms.product.controller.ProductController;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {
        ProductController.class,
        AdminController.class
})
@Import({
        SecurityConfig.class,
        ProductService.class,
        CurrentUsernameWebMvcConfig.class,
        CurrentUsernameArgumentResolver.class
})
@TestPropertySource(properties = {
        "spring.security.oauth2.client.registration.keycloak.client-secret=test-secret",
        "spring.security.oauth2.client.provider.keycloak.issuer-uri=http://localhost:8180/realms/warehouse",
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/warehouse"
})
class ApiSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductRepository productRepository;

    @MockitoBean
    private ProductMapper productMapper;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void resetMocks() {
        reset(productRepository, productMapper);
    }

    @Test
    void unauthenticatedUser_cannotAccessProductsApi()
            throws Exception {

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(productRepository, productMapper);
    }

    @Test
    void authenticatedUser_canAccessProductsApi()
            throws Exception {

        when(productRepository.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/products")
                        .with(user("warehouse-user").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(productRepository).findAll();
    }

    @Test
    void user_cannotAccessAdminEndpoint() throws Exception {

        mockMvc.perform(get("/api/admin/ping")
                        .with(user("warehouse-user").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_canAccessAdminEndpoint() throws Exception {

        mockMvc.perform(get("/api/admin/ping")
                        .with(user("warehouse-admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Admin access granted"))
                .andExpect(jsonPath("$.username")
                        .value("warehouse-admin"));
    }

    @Test
    void user_cannotDeleteProduct() throws Exception {

        mockMvc.perform(delete("/api/products/{id}", 1L)
                        .with(user("warehouse-user").roles("USER"))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productRepository, productMapper);
    }

    @Test
    void admin_canDeleteProduct() throws Exception {

        Product product = createProduct();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        mockMvc.perform(delete("/api/products/{id}", 1L)
                        .with(user("warehouse-admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(productRepository).findById(1L);
        verify(productRepository).delete(product);
    }

    @Test
    void authenticatedUser_cannotPostWithoutCsrfToken()
            throws Exception {

        String json = """
                {
                    "sku": "SKU-001",
                    "name": "Test product",
                    "quantity": 10,
                    "price": 19.99
                }
                """;

        mockMvc.perform(post("/api/products")
                        .with(user("warehouse-user").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());

        verifyNoInteractions(productRepository, productMapper);
    }

    private Product createProduct() {
        Product product = new Product();

        product.setId(1L);
        product.setSku("SKU-001");
        product.setName("Test product");
        product.setDescription("Test description");
        product.setQuantity(10);

        return product;
    }
}
