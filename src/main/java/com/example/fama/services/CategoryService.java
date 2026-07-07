package com.example.fama.services;

import com.example.fama.models.dto.CategoryDto;
import com.example.fama.models.dto.OrderDto;
import com.example.fama.models.requests.CategoryRequest;
import com.example.fama.models.requests.OrderRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Pageable;

public interface CategoryService {

    IamResponse<CategoryDto> create(@NotNull @Valid CategoryRequest request);

    IamResponse<CategoryDto> update(String Status, Long id);

    IamResponse<CategoryDto> delete(Long Id);
}
