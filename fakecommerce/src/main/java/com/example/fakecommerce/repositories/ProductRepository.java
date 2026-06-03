package com.example.fakecommerce.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import com.example.fakecommerce.schema.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(String category);

    @Query(nativeQuery = true, value = "SELECT DISTINCT category FROM products")
    List<String> findAllCategories();
}