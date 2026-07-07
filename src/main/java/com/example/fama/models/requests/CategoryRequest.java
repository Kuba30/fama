package com.example.fama.models.requests;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotNull(message = "category name is required")
    private String categoryName;
}
