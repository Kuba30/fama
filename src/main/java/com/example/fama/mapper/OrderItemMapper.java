package com.example.fama.mapper;

import com.example.fama.models.dto.OrderItemDto;
import com.example.fama.models.entities.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(expression = "java(orderItem.getUnitPrice().multiply(new java.math.BigDecimal(orderItem.getQuantity())))", target = "subtotal")
    OrderItemDto toDTO(OrderItem orderItem);
}
