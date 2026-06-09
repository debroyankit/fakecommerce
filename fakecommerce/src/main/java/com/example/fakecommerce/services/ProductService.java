package com.example.fakecommerce.services;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import com.example.fakecommerce.dtos.*;
import com.example.fakecommerce.repositories.ProductRepository;
import com.example.fakecommerce.schema.*;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;   // ← injected to resolve category by ID

    public List<GetProductResponseDto> getAllProducts() {
        return productRepository.findAll().stream()
            .map(p -> GetProductResponseDto.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .price(p.getPrice())
                .image(p.getImage())
                .rating(p.getRating())
                .build())
            .collect(Collectors.toList());
    }

    public GetProductResponseDto getProductById(Long id) {
        return productRepository.findById(id)
            .map(p -> GetProductResponseDto.builder()
                .id(p.getId())
                .title(p.getTitle())
                .description(p.getDescription())
                .price(p.getPrice())
                .image(p.getImage())
                .rating(p.getRating())
                .build())
            .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public GetProductWithDetailsResponseDto getProductWithDetailsById(Long id) {
        Product product = productRepository.findProductWithDetailsById(id).get(0);
        return GetProductWithDetailsResponseDto.builder()
            .id(product.getId())
            .title(product.getTitle())
            .description(product.getDescription())
            .price(product.getPrice())
            .category(product.getCategory().getName())  // safe — JOIN FETCH loaded it
            .image(product.getImage())
            .rating(product.getRating())
            .build();
    }

    public Product createProduct(CreateProductRequestDto requestDto) {
        Category category = categoryService.getCategoryById(requestDto.getCategoryId());
        Product newProduct = Product.builder()
            .title(requestDto.getTitle())
            .description(requestDto.getDescription())
            .image(requestDto.getImage())
            .price(requestDto.getPrice())
            .category(category)         
            .rating(requestDto.getRating())
            .build();
        return productRepository.save(newProduct);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory_Name(category);
    }

    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }
}