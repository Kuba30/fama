package com.example.fama.models.dto;

import lombok.Data;
import lombok.Value;

import java.io.Serializable;
import java.util.Set;

@Data
public class CategoryDto implements Serializable {
    private Integer id;
    private String name;
//    private Set<ProductDto> products;
}