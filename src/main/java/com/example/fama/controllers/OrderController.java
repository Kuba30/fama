package com.example.fama.controllers;

import com.example.fama.models.dto.OrderDto;
import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.entities.Product;
import com.example.fama.models.requests.OrderRequest;
import com.example.fama.models.requests.ProductRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.services.OrderService;
import com.example.fama.services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@RequestMapping("/order")
@Slf4j
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService service;

    @GetMapping("/all")
    public ResponseEntity<IamResponse<PaginationResponse<OrderDto>>> getAll(
            @RequestParam(defaultValue = "1")  int page,
            @RequestParam(defaultValue = "10") int limit) {
        log.trace("GET /api/orders/all page={} limit={}", page, limit);

        Pageable pageable = PageRequest.of(
                Math.max(0, page - 1),
                Math.min(limit, 50)
        );
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @GetMapping("/getById")
    public ResponseEntity<IamResponse<OrderDto>> getById(@RequestParam Long id) {
        log.trace("fetching product: {}", id);
        IamResponse<OrderDto> product = service.getById(id);
        log.trace("found product: {}", id);
        return ResponseEntity.ok(product);
    }

    @PostMapping("/place")
    public ResponseEntity<IamResponse<OrderDto>> placeOrder(
            @RequestBody @Valid OrderRequest request
    ) {
        log.trace("placing order: {}", request);
        IamResponse<OrderDto> response = service.placeOrder(request, 1L);

        log.trace("placed order: {}", request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IamResponse<OrderDto>> updateOrder(
            @RequestBody String status,
            @PathVariable(name = "id") Long id
    ){
        log.trace("updating order: {}", id);

        IamResponse<OrderDto> response = service.updateOrder(status, id);

        log.trace("updated order: {}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<IamResponse<OrderDto>> deleteApplication(
            @PathVariable(name = "id") Long id
    ){
        log.trace("calcel order: {}", id);
        IamResponse<OrderDto> response = service.cancelOrder(id);

        log.trace("canceled order: {}", id);
        return ResponseEntity.ok(response);
    }
}
