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
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;


    @Transactional
    @Override
    public IamResponse<ProductDto> create(ProductRequest request) {

        Product product = productMapper.toEntity(request);
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        product.setCreatedAt(Instant.now());

        Product saved = productRepository.save(product);
        ProductDto productDto = productMapper.toDTO(saved);
        return IamResponse.success(productDto);
    }

    @Transactional
    @Override
    public IamResponse<ProductDto> update(ProductRequest request, Long id) {


        Product product = productRepository.findById(id).
                orElseThrow(() -> new RuntimeException("Product not found"));
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        productMapper.updateEntity(request, product);
        productRepository.save(product);
        ProductDto productDto = productMapper.toDTO(product);
        return IamResponse.success(productDto);
    }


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

    @Transactional
    @Override
    public IamResponse<ProductDto> delete(Long Id) {
        Product product = productRepository.findById(Id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        productRepository.delete(product);
        return IamResponse.success(productMapper.toDTO(product));
    }

    @Transactional(readOnly = true)
    @Override
    public IamResponse<List<ProductDto>> searchProducts(String keyword) {
        return IamResponse.success(productMapper.toDTOList(productRepository.searchProducts(keyword)));
    }
}
