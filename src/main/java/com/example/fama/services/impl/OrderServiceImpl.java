package com.example.fama.services.impl;

import com.example.fama.mapper.OrderMapper;
import com.example.fama.models.dto.OrderDto;
import com.example.fama.models.entities.Order;
import com.example.fama.models.entities.OrderItem;
import com.example.fama.models.entities.Product;
import com.example.fama.models.entities.User;
import com.example.fama.models.requests.OrderItemRequest;
import com.example.fama.models.requests.OrderRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.repositories.OrderRepository;
import com.example.fama.repositories.ProductRepository;
import com.example.fama.repositories.UserRepository;
import com.example.fama.services.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor

public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final OrderMapper mapper;
    private final UserRepository userRepo;



    @Override
    public IamResponse<PaginationResponse<OrderDto>> findAll(Pageable pageable) {
        Page<Order> Page = orderRepo.findAll(pageable);

        List<OrderDto> dtos = Page.getContent()
                .stream()
                .map(mapper::toDTO)
                .toList();

        PaginationResponse<OrderDto> response = new PaginationResponse<>(
                dtos,
                Page.getNumber() + 1,
                Page.getSize(),
                Page.getTotalElements(),
                Page.getTotalPages(),
                Page.isLast()
        );

        return IamResponse.success(response);
    }

    @Transactional
    @Override
    public IamResponse<OrderDto> placeOrder(OrderRequest request, Long userId) {

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(request.getShippingAddress());
        order.setStatus("PENDING");
        order.setCreatedAt(Instant.now());

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepo.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "Product not found: " + itemRequest.getProductId()));

            if (product.getStock() < itemRequest.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for product: " + product.getName());
            }

            // decrement stock
            product.setStock(product.getStock() - itemRequest.getQuantity());
            productRepo.save(product);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(product.getPrice());

            items.add(item);
            total = total.add(product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
        }

        order.setOrderItems(new java.util.LinkedHashSet<>(items));
        order.setTotalPrice(total);

        Order saved = orderRepo.save(order);

        return IamResponse.success(mapper.toDTO(saved));
    }

    @Transactional
    @Override
    public IamResponse<OrderDto> updateOrder(String status, Long id) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        List<String> validStatuses = List.of(
                "PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");
        if (!validStatuses.contains(status)) {
            throw new RuntimeException("Invalid status: " + status);
        }

        order.setStatus(status);
        return IamResponse.success(mapper.toDTO(orderRepo.save(order)));
    }

    @Transactional
    @Override
    public IamResponse<OrderDto> cancelOrder(Long Id) {
        Order order = orderRepo.findById(Id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getStatus().equals("PENDING")) {
            throw new RuntimeException("Only PENDING orders can be cancelled");
        }

        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepo.save(product);
        }

        order.setStatus("CANCELLED");
        orderRepo.save(order);
        return IamResponse.success(null);
    }

    @Override
    public IamResponse<OrderDto> getById(Long id) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return IamResponse.success(mapper.toDTO(order));
    }

}
