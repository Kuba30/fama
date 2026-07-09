package com.example.fama.mapper;

import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.entities.Product;
import com.example.fama.models.requests.ProductRequest;
import org.hibernate.type.descriptor.DateTimeUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {DateTimeUtils.class, Object.class}
)
public interface ProductMapper {

    // Entity → DTO

    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    ProductDto toDTO(Product product);
    List<ProductDto> toDTOList(List<Product> products);

    // Request → Entity (for create)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    Product toEntity(ProductRequest request);

    // Request → existing Entity (for update)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    void updateEntity(ProductRequest request, @MappingTarget Product product);
}