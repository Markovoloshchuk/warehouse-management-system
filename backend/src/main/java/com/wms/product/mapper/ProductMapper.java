package com.wms.product.mapper;

import com.wms.product.dto.ProductDto;
import com.wms.product.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductDto toDto(Product product);

    @Mapping(target = "id", ignore = true)
    Product toEntity(ProductDto productDto);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(
            ProductDto productDto,
            @MappingTarget Product product
    );
}