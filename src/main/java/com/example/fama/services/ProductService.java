package com.example.fama.services;

import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.requests.ProductRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.repositories.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.data.domain.Pageable;

import java.io.Serializable;
import java.util.List;

public interface ProductService{
    IamResponse<PaginationResponse<ProductDto>> findAll(Pageable pageable);

    IamResponse<ProductDto> createApplication(@NotNull @Valid ProductRequest request);

    IamResponse<ProductDto> updateApplication(@NotNull @Valid ProductRequest request, Long id);

    IamResponse<ProductDto> deleteApplication(Long Id);

    IamResponse<List<ProductDto>> searchProducts(String keyword);
}
