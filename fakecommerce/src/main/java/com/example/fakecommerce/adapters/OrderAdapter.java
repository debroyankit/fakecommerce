package com.example.fakecommerce.adapters;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.fakecommerce.dtos.GetOrderResponseDto;
import com.example.fakecommerce.dtos.OrderItemResponseDto;
import com.example.fakecommerce.repositories.OrderproductsRepository;
import com.example.fakecommerce.schema.Order;
import com.example.fakecommerce.schema.OrderProducts;

import lombok.RequiredArgsConstructor;


@Component
@RequiredArgsConstructor
public class OrderAdapter { 
 
    
    private final OrderproductsRepository orderproductsRepository;

    public List<GetOrderResponseDto> mapToGetOrderResponseDtoList(List<Order> orders) {
        return orders.stream()
                .map(this::mapToGetOrderResponseDto)
                .collect(Collectors.toList());
    }

    public GetOrderResponseDto mapToGetOrderResponseDto(Order order) {

        List<OrderProducts> orderProducts = orderproductsRepository.findByOrderId(order.getId());
        List<OrderItemResponseDto> items = mapToOrderItemResponseDto(orderProducts);
        
        return GetOrderResponseDto.builder()
            .id(order.getId())
            .status(order.getOrderStatus())
            .createdAt(order.getCreatedAt())
            .updatedAt(order.getUpdatedAt())
            .items(items)
            .build();

    }

    public List<OrderItemResponseDto> mapToOrderItemResponseDto(List<OrderProducts> orderProducts) {
        return orderProducts.stream()
            .map(op -> OrderItemResponseDto.builder()
                .productId(op.getProduct().getId())
                .quantity(op.getQuantity())
                .productName(op.getProduct().getTitle())
                .productPrice(op.getProduct().getPrice())
                .productImage(op.getProduct().getImage())
                .subTotal(op.getProduct().getPrice().multiply(BigDecimal.valueOf(op.getQuantity())))
                .build())
            .collect(Collectors.toList());
    }
}