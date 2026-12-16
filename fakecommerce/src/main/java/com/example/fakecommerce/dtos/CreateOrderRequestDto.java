package com.example.fakecommerce.dtos;

import java.util.List;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateOrderRequestDto {
    private List<OrderItemRequestDto> orderItems;
}
