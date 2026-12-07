
package com.wms.product.validation;

import com.wms.product.dto.ProductDto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ValidProductPricingTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void validProductWithPositiveQuantityAndPrice_hasNoViolations() {

        ProductDto product = createProduct(
                10,
                new BigDecimal("100.00")
        );

        Set<ConstraintViolation<ProductDto>> violations =
                validator.validate(product);

        assertTrue(violations.isEmpty());
    }

    @Test
    void validProductWithZeroQuantityAndPrice_hasNoViolations() {

        ProductDto product = createProduct(
                0,
                BigDecimal.ZERO
        );

        Set<ConstraintViolation<ProductDto>> violations =
                validator.validate(product);

        assertTrue(violations.isEmpty());
    }

    @Test
    void productInStockWithZeroPrice_hasCustomViolation() {

        ProductDto product = createProduct(
                5,
                BigDecimal.ZERO
        );

        Set<ConstraintViolation<ProductDto>> violations =
                validator.validate(product);

        assertEquals(1, violations.size());

        ConstraintViolation<ProductDto> violation =
                violations.iterator().next();

        assertEquals("price", violation.getPropertyPath().toString());

        assertEquals(
                "Price must be greater than zero when quantity is greater than zero",
                violation.getMessage()
        );
    }

    @Test
    void productWithZeroQuantityAndPositivePrice_hasNoViolations() {

        ProductDto product = createProduct(
                0,
                new BigDecimal("50.00")
        );

        Set<ConstraintViolation<ProductDto>> violations =
                validator.validate(product);

        assertTrue(violations.isEmpty());
    }

    private ProductDto createProduct(
            Integer quantity,
            BigDecimal price
    ) {

        ProductDto product = new ProductDto();

        product.setSku("SKU-001");
        product.setName("Test product");
        product.setQuantity(quantity);
        product.setPrice(price);

        return product;
    }
}
