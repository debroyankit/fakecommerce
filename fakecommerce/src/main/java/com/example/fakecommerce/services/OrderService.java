package com.example.fakecommerce.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.fakecommerce.adapters.OrderAdapter;
import com.example.fakecommerce.dtos.GetOrderResponseDto;
import com.example.fakecommerce.repositories.OrderRespository;
import com.example.fakecommerce.repositories.OrderproductsRepository;
import com.example.fakecommerce.repositories.ProductRepository;
import com.example.fakecommerce.schema.Order;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRespository orderRespository;
    private final OrderproductsRepository orderproductsRepository;
    private final ProductRepository productRepository;
    private final OrderAdapter orderAdapter;


    public List<GetOrderResponseDto> getAllOrders() {

        List<Order> orders = orderRespository.findAll();
        return orderAdapter.mapToGetOrderResponseDtoList(orders);

    }
}