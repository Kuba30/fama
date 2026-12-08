package com.example.fama.controllers;

import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.entities.Product;
import com.example.fama.models.requests.ProductRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.repositories.ProductRepository;
import com.example.fama.services.ProductService;
import com.example.fama.services.StorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RequestMapping("/product")
@Slf4j
@RestController
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final StorageService storageService;
    private final ProductRepository productRepository;

    @GetMapping("/all")
    public ResponseEntity<IamResponse<PaginationResponse<ProductDto>>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        log.trace("GET /product/all page={} limit={}", page, limit);

        Pageable pageable = PageRequest.of(
                Math.max(0, page - 1),
                Math.min(limit, 50)
        );
        return ResponseEntity.ok(productService.findAll(pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<IamResponse<List<ProductDto>>> getByName(@RequestParam String keyword) {
        log.trace("searching product: {}", keyword);
        IamResponse<List<ProductDto>> products = productService.searchProducts(keyword);
        log.trace("found products for keyword: {}", keyword);
        return ResponseEntity.ok(products);
    }

    @PostMapping(
            value = "/create/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<IamResponse<ProductDto>> create(
            @RequestPart("data") @Valid ProductRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        log.trace("POST /product/create/upload name={}", request.getName());

            IamResponse<ProductDto> response = productService.create(request, image);
            return ResponseEntity.ok(response);

    }

    @PutMapping(
            value = "/update/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<IamResponse<ProductDto>> update(
            @RequestPart("id") Long id,
            @RequestPart("data") @Valid ProductRequest request,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) {
        log.trace("PUT /product/update/upload id={}, name={}", id, request.getName());

            // Update product
            IamResponse<ProductDto> response = productService.update(request, id, image);
            return ResponseEntity.ok(response);


    }

    @GetMapping("/{id}")
    public ResponseEntity<IamResponse<ProductDto>> getById(
            @PathVariable Long id
    ) {
        log.trace("getting by id product: {}", id);
        IamResponse<ProductDto> response = productService.getById(id);
        log.trace("got by Id product: {}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<IamResponse<ProductDto>> delete(
            @PathVariable Long id
    ) {
        log.trace("deleting product: {}", id);

            IamResponse<ProductDto> response = productService.delete(id);
            log.trace("deleted product: {}", id);
            return ResponseEntity.ok(response);

    }
}