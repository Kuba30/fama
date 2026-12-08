package com.example.fama.models.dto;

import com.example.fama.models.entities.Category;
import com.example.fama.models.entities.OrderItem;
import com.example.fama.models.entities.Product;
import lombok.Data;
import lombok.Value;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;


@Data
public class ProductDto implements Serializable {
    private Long id;

    private String name;

    private BigDecimal price;

    private Integer stock;

    private String imageUrl;

    private String description;

    private Long categoryId;

    private String categoryName;

    private Instant createdAt;
}