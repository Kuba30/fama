package com.example.fama.services.impl;

import com.example.fama.mapper.CategoryMapper;
import com.example.fama.models.dto.CategoryDto;
import com.example.fama.models.entities.Category;
import com.example.fama.models.requests.CategoryRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.repositories.CategoryRepository;
import com.example.fama.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepo;
    private final CategoryMapper mapper;



    @Override
    public IamResponse<CategoryDto> create(CategoryRequest request) {
        Category category = new Category();
        category.setName(request.getCategoryName());
        Category saved = categoryRepo.save(category);
        return IamResponse.success(mapper.toDto(saved));
    }


    @Override
    public IamResponse<CategoryDto> update(String NewName, Long id) {
        Category category = categoryRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        category.setName(NewName);
        Category saved = categoryRepo.save(category);
        return IamResponse.success(mapper.toDto(saved));
    }

    @Override
    public IamResponse<CategoryDto> delete(Long Id) {
        Category category = categoryRepo.findById(Id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        categoryRepo.delete(category);
        return IamResponse.success(mapper.toDto(category));
    }
}
