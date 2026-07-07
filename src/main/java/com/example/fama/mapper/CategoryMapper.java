package com.example.fama.mapper;

import com.example.fama.models.dto.CategoryDto;
import com.example.fama.models.entities.Category;
import org.hibernate.type.descriptor.DateTimeUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(
        componentModel = "spring"
)
public interface CategoryMapper {
//    @Mapping(target = "products", source = "products.")
    CategoryDto toDto(Category category);
    List<CategoryDto> toDTOList(List<Category> categories);
}