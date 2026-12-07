
package com.wms.product.service;

import com.wms.product.dto.ProductDto;
import com.wms.product.entity.Product;
import com.wms.product.mapper.ProductMapper;
import com.wms.product.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;


    @Test
    void getAllProducts_returnsMappedProducts() {
        Product firstProduct = createProductEntity(1L);
        Product secondProduct = createProductEntity(2L);

        ProductDto firstDto = createProductDto(1L);
        ProductDto secondDto = createProductDto(2L);

        when(productRepository.findAll())
                .thenReturn(List.of(firstProduct, secondProduct));

        when(productMapper.toDto(firstProduct)).thenReturn(firstDto);
        when(productMapper.toDto(secondProduct)).thenReturn(secondDto);

        List<ProductDto> result = productService.getAllProducts();

        assertEquals(2, result.size());
        assertSame(firstDto, result.get(0));
        assertSame(secondDto, result.get(1));

        verify(productRepository).findAll();

        ArgumentCaptor<Product> productCaptor =
                ArgumentCaptor.forClass(Product.class);

        verify(productMapper, times(2)).toDto(productCaptor.capture());

        List<Product> mappedProducts = productCaptor.getAllValues();

        assertEquals(2, mappedProducts.size());
        assertSame(firstProduct, mappedProducts.get(0));
        assertSame(secondProduct, mappedProducts.get(1));

        verifyNoMoreInteractions(productRepository, productMapper);
    }

    @Test
    void createProduct_propagatesExceptionWhenSavingFails() {
        ProductDto inputDto = createProductDto(null);
        Product newProduct = createProductEntity(null);

        IllegalStateException persistenceException =
                new IllegalStateException("Simulated persistence failure");

        when(productMapper.toEntity(inputDto)).thenReturn(newProduct);
        when(productRepository.save(newProduct))
                .thenThrow(persistenceException);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> productService.createProduct(inputDto)
        );

        assertSame(persistenceException, exception);

        verify(productMapper).toEntity(inputDto);
        verify(productRepository).save(newProduct);
        verify(productMapper, never()).toDto(any());
    }

    @Test
    void getAllProducts_returnsEmptyListWhenNoProductsExist() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<ProductDto> result = productService.getAllProducts();

        assertEquals(List.of(), result);

        verify(productRepository).findAll();
        verifyNoInteractions(productMapper);
    }

    @Test
    void getProductById_returnsProductWhenFound() {
        Long productId = 1L;

        Product product = createProductEntity(productId);
        ProductDto expectedDto = createProductDto(productId);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        when(productMapper.toDto(product)).thenReturn(expectedDto);

        ProductDto result = productService.getProductById(productId);

        assertSame(expectedDto, result);

        verify(productRepository).findById(productId);
        verify(productMapper).toDto(product);
    }

    @Test
    void getProductById_throwsNotFoundWhenProductDoesNotExist() {
        Long productId = 999L;

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.getProductById(productId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(productMapper, never()).toDto(any());
    }

    @Test
    void createProduct_savesAndReturnsCreatedProduct() {
        ProductDto inputDto = createProductDto(null);
        Product newProduct = createProductEntity(null);
        Product savedProduct = createProductEntity(1L);
        ProductDto expectedDto = createProductDto(1L);

        when(productMapper.toEntity(inputDto)).thenReturn(newProduct);
        when(productRepository.save(newProduct)).thenReturn(savedProduct);
        when(productMapper.toDto(savedProduct)).thenReturn(expectedDto);

        ProductDto result = productService.createProduct(inputDto);

        assertSame(expectedDto, result);

        verify(productMapper).toEntity(inputDto);
        verify(productRepository).save(newProduct);
        verify(productMapper).toDto(savedProduct);
    }

    @Test
    void updateProduct_updatesAndReturnsProductWhenFound() {
        Long productId = 1L;

        Product existingProduct = createProductEntity(productId);
        ProductDto inputDto = createProductDto(productId);
        ProductDto expectedDto = createProductDto(productId);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(existingProduct));

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        when(productMapper.toDto(existingProduct))
                .thenReturn(expectedDto);

        ProductDto result = productService.updateProduct(
                productId,
                inputDto
        );

        assertSame(expectedDto, result);

        verify(productMapper).updateEntityFromDto(
                inputDto,
                existingProduct
        );

        verify(productRepository).save(existingProduct);
        verify(productMapper).toDto(existingProduct);
    }

    @Test
    void updateProduct_throwsNotFoundWhenProductDoesNotExist() {
        Long productId = 999L;
        ProductDto inputDto = createProductDto(productId);

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.updateProduct(productId, inputDto)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(productMapper, never())
                .updateEntityFromDto(any(), any());

        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteProduct_deletesProductWhenFound() {
        Long productId = 1L;
        Product product = createProductEntity(productId);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        productService.deleteProduct(productId);

        verify(productRepository).findById(productId);
        verify(productRepository).delete(product);
    }

    @Test
    void deleteProduct_throwsNotFoundWhenProductDoesNotExist() {
        Long productId = 999L;

        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.deleteProduct(productId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(productRepository, never()).delete(any());
    }

    private Product createProductEntity(Long id) {
        Product product = new Product();

        product.setId(id);
        product.setSku("SKU-" + id);
        product.setName("Test product " + id);
        product.setDescription("Test description");
        product.setQuantity(10);
        product.setPrice(new BigDecimal("19.99"));

        return product;
    }

    private ProductDto createProductDto(Long id) {
        ProductDto dto = new ProductDto();

        dto.setId(id);
        dto.setSku("SKU-" + id);
        dto.setName("Test product " + id);
        dto.setDescription("Test description");
        dto.setQuantity(10);
        dto.setPrice(new BigDecimal("19.99"));

        return dto;
    }
}
