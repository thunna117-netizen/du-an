package com.anhthu.jewelry.repository;

import com.anhthu.jewelry.model.Product;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {


    List<Product> findTop4ByOrderByProductIdDesc();
    List<Product> findByCategory_CategoryId(Integer categoryId);
    List<Product> findByProductNameContainingIgnoreCase(String keyword);
    List<Product> findByProductNameContainingIgnoreCaseAndCategory_CategoryId(String keyword, Integer categoryId);

    @Query("SELECT p FROM Product p WHERE p.stockQuantity < 5")
    List<Product> findLowStockProducts();

    @Query("SELECT p FROM Product p WHERE " +
            "LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) AND " +
            "p.price >= :minPrice AND " +
            "p.price <= :maxPrice AND " +
            "(:categoryId IS NULL OR p.category.categoryId = :categoryId) AND " +
            "(:brand IS NULL OR p.brand = :brand)")
    List<Product> filterProducts(
            @Param("keyword") String keyword,
            @Param("minPrice") Double minPrice,
            @Param("maxPrice") Double maxPrice,
            @Param("categoryId") Integer categoryId,
            @Param("brand") String brand,
            Sort sort);
    @Query("SELECT DISTINCT p.brand FROM Product p WHERE p.brand IS NOT NULL AND p.brand != ''")
    List<String> findAllBrands();


}