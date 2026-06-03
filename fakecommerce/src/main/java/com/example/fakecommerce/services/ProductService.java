package com.example.fakecommerce.services;

import java.util.List;
import org.springframework.stereotype.Service;
import com.example.fakecommerce.dtos.CreateProductRequestDto;
import com.example.fakecommerce.repositories.ProductRepository;
import com.example.fakecommerce.schema.Product;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository ProductRepository;

    public List<Product> getAllProducts() {
        return ProductRepository.findAll();
    }

    public Product getProductById(Long id) {
        return ProductRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public Product createProduct(CreateProductRequestDto requestDto) {
        Product newProduct = Product.builder()
            .title(requestDto.getTitle())
            .description(requestDto.getDescription())
            .image(requestDto.getImage())
            .price(requestDto.getPrice())
            .category(requestDto.getCategory())
            .rating(requestDto.getRating())
            .build();

        return ProductRepository.save(newProduct);
    }

    public void deleteProduct(Long id) {
        ProductRepository.deleteById(id);
    }

    public List<Product> getProductsByCategory(String category) {
        return ProductRepository.findByCategory(category);
    }

    public List<String> getAllCategories() {
        return ProductRepository.findAllCategories();
    }
}
