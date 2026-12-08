package com.example.fama.services;

import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.requests.ProductRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.repositories.ProductRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;

public interface ProductService{
    IamResponse<PaginationResponse<ProductDto>> findAll(Pageable pageable);

    IamResponse<ProductDto> create(@NotNull @Valid ProductRequest request, MultipartFile file);

    IamResponse<ProductDto> update(@NotNull @Valid ProductRequest request, Long id, MultipartFile file);

    IamResponse<ProductDto> delete(Long Id);

    IamResponse<List<ProductDto>> searchProducts(String keyword);

    IamResponse<ProductDto> getById(Long id);
}
