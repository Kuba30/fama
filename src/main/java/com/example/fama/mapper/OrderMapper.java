package com.example.fama.mapper;

import com.example.fama.models.dto.OrderDto;
import com.example.fama.models.entities.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring", uses = {OrderItemMapper.class}) // ← add uses
public interface OrderMapper {

    @Mapping(source = "orderItems", target = "orderItems")
    OrderDto toDTO(Order order);
}