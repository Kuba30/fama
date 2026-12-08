package com.example.fama.repositories;

import com.example.fama.models.dto.ProductDto;
import com.example.fama.models.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    @Query("SELECT p FROM Product p WHERE "+
    "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchProducts(String keyword);

    // atomic decrement
    @Modifying
    @Query("""
        UPDATE Product p
        SET p.stock = p.stock - :quantity
        WHERE p.id = :id
        AND p.stock >= :quantity
    """)
    int decrementStock(@Param("id") Long id,
                       @Param("quantity") int quantity);

    // atomic increment — for cancellation
    @Modifying
    @Query("""
        UPDATE Product p
        SET p.stock = p.stock + :quantity
        WHERE p.id = :id
    """)
    int incrementStock(@Param("id") Long id,
                       @Param("quantity") int quantity);



}