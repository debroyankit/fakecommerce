package com.example.fakecommerce.controllers;
import java.util.List;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import lombok.RequiredArgsConstructor;
import com.example.fakecommerce.services.ProductService;
import com.example.fakecommerce.schema.Product;
import com.example.fakecommerce.dtos.*;

import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // @GetMapping
    // public List<Product> getAllProducts() {
    //     return productService.getAllProducts();
    // }

    @PostMapping
    public Product createProduct(@RequestBody CreateProductRequestDto requestDto) {
        return productService.createProduct(requestDto);
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }


    @GetMapping
    public List<GetProductResponseDto> getAllProducts() {       
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public GetProductResponseDto getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @GetMapping("/{id}/details")                              
    public GetProductWithDetailsResponseDto getProductWithDetailsById(@PathVariable Long id) {
        return productService.getProductWithDetailsById(id);
    }
    
}