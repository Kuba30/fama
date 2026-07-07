package com.example.fama.mapper;

import com.example.fama.models.dto.OrderDto;
import com.example.fama.models.entities.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.name", target = "userName")
    @Mapping(source = "orderItems", target = "orderItems")
    OrderDto toDTO(Order order);
}