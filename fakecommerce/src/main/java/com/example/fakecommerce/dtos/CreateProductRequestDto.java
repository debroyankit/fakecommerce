package com.example.fakecommerce.dtos;

import java.math.BigDecimal;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateProductRequestDto {
    private String title;
    private String description;
    private String image;
    private BigDecimal price;
    private Long categoryId;        
    private String rating;
}