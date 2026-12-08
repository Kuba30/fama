package com.example.fama.services.impl;

import com.example.fama.kafka.NotificationProducer;
import com.example.fama.mapper.OrderMapper;
import com.example.fama.models.dto.OrderDto;
import com.example.fama.models.entities.AuthUser;
import com.example.fama.models.entities.Order;
import com.example.fama.models.entities.OrderItem;
import com.example.fama.models.entities.Product;
import com.example.fama.models.requests.OrderItemRequest;
import com.example.fama.models.requests.OrderRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.redis.DistributedLock;
import com.example.fama.repositories.AuthUserRepository;
import com.example.fama.repositories.OrderRepository;
import com.example.fama.repositories.ProductRepository;
import com.example.fama.security.JwtService;
import com.example.fama.services.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;
    private final OrderMapper mapper;
    private final JwtService jwtService;
    private final NotificationProducer notificationProducer;
    private final AuthUserRepository authUserRepo;
    private final RedissonClient redissonClient;

    private Long getCurrentUserId() {
        String token = SecurityContextHolder.getContext()
                .getAuthentication()
                .getCredentials()
                .toString();
        return jwtService.extractUserId(token);
    }

    @Override
    @Transactional(readOnly = true)
    public IamResponse<PaginationResponse<OrderDto>> findAll(Pageable pageable) {
        Page<Order> page = orderRepo.findAll(pageable); // lowercase 'page'

        List<OrderDto> dtos = page.getContent()
                .stream()
                .map(mapper::toDTO)
                .toList();

        PaginationResponse<OrderDto> response = new PaginationResponse<>(
                dtos,
                page.getNumber() + 1,
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );

        return IamResponse.success(response);
    }

    @Override
    @Transactional
    @DistributedLock(key = "order") // ← annotation handles lock automatically
    public IamResponse<OrderDto> placeOrder(OrderRequest request) {
        Long userId = getCurrentUserId();
        log.debug("Placing order userId={}", userId);

        // fetch user from auth schema
        AuthUser authUser = authUserRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = new Order();
        order.setUserId(userId);
        order.setShippingAddress(request.getShippingAddress());
        order.setStatus("PENDING");
        order.setCreatedAt(Instant.now());

        List<OrderItem> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepo.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException(
                            "Product not found: " + itemRequest.getProductId()));

            // pre-check with clear message
            if (product.getStock() <= 0) {
                throw new RuntimeException(
                        product.getName() + " is out of stock");
            }

            if (product.getStock() < itemRequest.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for: " + product.getName() +
                                " (requested: " + itemRequest.getQuantity() +
                                ", available: " + product.getStock() + ")");
            }

            // atomic decrement ← replaces manual setStock()
            int updated = productRepo.decrementStock(
                    itemRequest.getProductId(),
                    itemRequest.getQuantity());

            if (updated == 0) {
                throw new RuntimeException(
                        "Stock just changed for: " + product.getName() +
                                " please try again");
            }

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
        log.debug("Order placed id={} total={}", saved.getId(), saved.getTotalPrice());

        notificationProducer.publishOrderPlaced(saved, authUser);

        return IamResponse.success(mapper.toDTO(saved));
    }

    @Override
    @Transactional
    public IamResponse<OrderDto> updateOrder(String status, Long id) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        List<String> validStatuses = List.of(
                "PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");

        if (!validStatuses.contains(status)) {
            throw new RuntimeException("Invalid status: " + status);
        }

        order.setStatus(status);
        Order saved = orderRepo.save(order);

         AuthUser user = authUserRepo.findById(order.getUserId())
                         .orElseThrow(() -> new RuntimeException("User not found"));

        notificationProducer.publishOrderStatusUpdated(saved, user);

        return IamResponse.success(mapper.toDTO(orderRepo.save(order)));
    }

    @Override
    @Transactional
    public IamResponse<OrderDto> cancelOrder(Long id) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getStatus().equals("PENDING")) {
            throw new RuntimeException("Only PENDING orders can be cancelled");
        }

        for (OrderItem item : order.getOrderItems()) {
            int updated = productRepo.incrementStock(
                    item.getProduct().getId(),
                    item.getQuantity());

            if (updated == 0) {
                log.warn("Failed to restore stock for product id={}",
                        item.getProduct().getId());
            }
        }

        order.setStatus("CANCELLED");
        orderRepo.save(order);
        return IamResponse.success(null);
    }

    @Override
    @Transactional(readOnly = true)
    public IamResponse<OrderDto> getById(Long id) {
        Order order = orderRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return IamResponse.success(mapper.toDTO(order));
    }
}