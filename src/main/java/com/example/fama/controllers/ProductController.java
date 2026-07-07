package com.example.fama.controllers;

import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.entities.Product;
import com.example.fama.models.requests.ProductRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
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

@RequestMapping("/product")
@Slf4j
@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/all")
    public ResponseEntity<IamResponse<PaginationResponse<ProductDto>>> getAll(
            @RequestParam(defaultValue = "1")  int page,
            @RequestParam(defaultValue = "10") int limit) {
        log.trace("GET /api/products/all page={} limit={}", page, limit);

        Pageable pageable = PageRequest.of(
                Math.max(0, page - 1),
                Math.min(limit, 50)
        );
        return ResponseEntity.ok(productService.findAll(pageable));
    }

    @GetMapping("/product/search")
    public ResponseEntity<IamResponse<List<ProductDto>>> getByName(@RequestParam String keyword) {
        log.trace("fetching product: {}", keyword);
        IamResponse<List<ProductDto>> products = productService.searchProducts(keyword);
        log.trace("found products for keyword: {}", keyword);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/create")
    public ResponseEntity<IamResponse<ProductDto>> createApplication(
            @RequestBody @Valid ProductRequest request
    ) {
        log.trace("creating product: {}", request.getName());
        IamResponse<ProductDto> response = productService
                .createApplication(request);

        log.trace("created product: {}", request.getName());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IamResponse<ProductDto>> updateApplication(
            @RequestBody ProductRequest request,
            @PathVariable(name = "id") Long id
    ){
        log.trace("updating product: {}", id);

        IamResponse<ProductDto> response = productService.updateApplication(request, id);

        log.trace("updated product: {}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<IamResponse<ProductDto>> deleteApplication(
            @PathVariable(name = "id") Long id
    ){
        log.trace("deleting product: {}", id);
        IamResponse<ProductDto> response = productService.deleteApplication(id);

        log.trace("deleted product: {}", id);
        return ResponseEntity.ok(response);
    }
}
