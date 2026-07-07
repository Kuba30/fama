package com.example.fama.services;

import com.example.fama.models.dto.OrderDto;
import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.requests.OrderRequest;
import com.example.fama.models.requests.ProductRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


public interface OrderService {
    IamResponse<PaginationResponse<OrderDto>> findAll(Pageable pageable);

    IamResponse<OrderDto> placeOrder(@NotNull @Valid OrderRequest request, Long userId);

    IamResponse<OrderDto> updateOrder(String Status, Long id);

    IamResponse<OrderDto> cancelOrder(Long Id);

    IamResponse<OrderDto> getById(Long id);
}
