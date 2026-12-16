package com.example.fakecommerce.dtos;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderItemRequestDto {
    
    private Long productId;

    private Integer quantity;
}
