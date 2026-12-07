
package com.wms.product.validation;

import com.wms.product.dto.ProductDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.math.BigDecimal;

public class ProductPricingValidator
        implements ConstraintValidator<ValidProductPricing, ProductDto> {

    @Override
    public boolean isValid(
            ProductDto productDto,
            ConstraintValidatorContext context
    ) {

        // Let other constraints handle missing values.
        if (productDto == null
                || productDto.getQuantity() == null
                || productDto.getPrice() == null) {
            return true;
        }

        // A product with zero stock can have a zero price.
        if (productDto.getQuantity() <= 0) {
            return true;
        }

        // Products in stock must have a price greater than zero.
        if (productDto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {

            context.disableDefaultConstraintViolation();

            context.buildConstraintViolationWithTemplate(
                            context.getDefaultConstraintMessageTemplate()
                    )
                    .addPropertyNode("price")
                    .addConstraintViolation();

            return false;
        }

        return true;
    }
}
