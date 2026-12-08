package com.example.fama.services.impl;

import com.example.fama.mapper.ProductMapper;
import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.entities.Category;
import com.example.fama.models.entities.Product;
import com.example.fama.models.requests.ProductRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.repositories.CategoryRepository;
import com.example.fama.repositories.ProductRepository;
import com.example.fama.services.ProductService;
import com.example.fama.services.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "products")
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final StorageService storageService;


    @CacheEvict(allEntries = true)
    @Override
    @Transactional
    public IamResponse<ProductDto> create(ProductRequest request, MultipartFile image) {
        log.debug("Creating product name={}", request.getName());

        if (image != null && !image.isEmpty()) {
            String imageUrl = storageService.uploadImage(image);
            request.setImageUrl(imageUrl);
            log.trace("Image uploaded: {}", imageUrl);
        }

        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setDescription(request.getDescription());
        product.setStock(request.getStock());
        product.setImageUrl(request.getImageUrl());
        product.setCreatedAt(Instant.now());

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        return IamResponse.success(
                productMapper.toDTO(productRepository.save(product)));
    }

    @CacheEvict(allEntries = true)
    @Override
    @Transactional
    public IamResponse<ProductDto> update(ProductRequest request, Long id, MultipartFile image) { // ← was updateApplication
        log.debug("Updating product id={}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        if (image != null && !image.isEmpty()) {
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                storageService.deleteImage(product.getImageUrl());
                log.trace("Deleted old image: {}", product.getImageUrl());
            }

            String imageUrl = storageService.uploadImage(image);
            request.setImageUrl(imageUrl);
            log.trace("New image uploaded: {}", imageUrl);
        }

        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setDescription(request.getDescription());
        product.setStock(request.getStock());

        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        return IamResponse.success(
                productMapper.toDTO(productRepository.save(product)));
    }



    @Cacheable
    @Override
    @Transactional(readOnly = true)
    public IamResponse<ProductDto> getById(Long id) {
        log.debug("Getting product id={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
        return IamResponse.success(productMapper.toDTO(product));
    }


    @Cacheable
    @Override
    @Transactional(readOnly = true)
    public IamResponse<PaginationResponse<ProductDto>> findAll(Pageable pageable) {

        Page<Product> productPage = productRepository.findAll(pageable);

        List<ProductDto> dtos = productPage.getContent()
                .stream()
                .map(productMapper::toDTO)
                .toList();

        PaginationResponse<ProductDto> response = new PaginationResponse<>(
                dtos,
                productPage.getNumber() + 1,   // back to 1-based
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.isLast()
        );

        return IamResponse.success(response);
    }

    @CacheEvict(allEntries = true)
    @Override
    @Transactional
    public IamResponse<ProductDto> delete(Long id) {
        log.debug("Deleting product id={}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            storageService.deleteImage(product.getImageUrl());
            log.trace("Deleted image for product: {}", id);
        }

        productRepository.deleteById(id);
        return IamResponse.success(null);
    }

    @Cacheable
    @Transactional(readOnly = true)
    @Override
    public IamResponse<List<ProductDto>> searchProducts(String keyword) {
        return IamResponse.success(productMapper.toDTOList(productRepository.searchProducts(keyword)));
    }
}
