package com.example.fama.controllers;

import com.example.fama.mapper.CategoryMapper;
import com.example.fama.models.dto.CategoryDto;
import com.example.fama.models.dto.OrderDto;
import com.example.fama.models.requests.CategoryRequest;
import com.example.fama.models.requests.OrderRequest;
import com.example.fama.models.response.IamResponse;
import com.example.fama.models.response.PaginationResponse;
import com.example.fama.repositories.CategoryRepository;
import com.example.fama.services.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/category")
@RequiredArgsConstructor
@RestController
@Slf4j
public class CategoryController {

    private final CategoryService service;
    private final CategoryRepository categoryRepo;
    private final CategoryMapper mapper;


    @GetMapping("/all")
    public ResponseEntity<IamResponse<List<CategoryDto>>> getAll() {
        log.info("Fetching all categories");
        List<CategoryDto> categoryDtos = mapper.toDTOList(categoryRepo.findAll());
        return ResponseEntity.ok(IamResponse.success(categoryDtos));
    }


    @PostMapping("/create")
    public ResponseEntity<IamResponse<CategoryDto>> create(
            @RequestBody @Valid CategoryRequest request
    ) {
        log.trace("creating category: {}", request);
        IamResponse<CategoryDto> response = service.create(request);

        log.trace("created category: {}", request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<IamResponse<CategoryDto>> updateOrder(
            @RequestBody String name,
            @PathVariable(name = "id") Long id
    ){
        log.trace("updating category: {}", id);

        IamResponse<CategoryDto> response = service.update(name, id);

        log.trace("updated category: {}", id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<IamResponse<CategoryDto>> delete(
            @PathVariable(name = "id") Long id
    ){
        log.trace("deleting category: {}", id);
        IamResponse<CategoryDto> response = service.delete(id);

        log.trace("deleted category: {}", id);
        return ResponseEntity.ok(response);
    }
}
