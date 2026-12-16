package com.example.fakecommerce.services;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.fakecommerce.adapters.OrderAdapter;
import com.example.fakecommerce.dtos.CreateOrderRequestDto;
import com.example.fakecommerce.dtos.GetOrderResponseDto;
import com.example.fakecommerce.dtos.OrderItemActionDto;
import com.example.fakecommerce.dtos.OrderItemResponseDto;
import com.example.fakecommerce.dtos.UpdateOrderRequestDto;
import com.example.fakecommerce.exceptions.ResourceNotFoundException;
import com.example.fakecommerce.repositories.OrderRespository;
import com.example.fakecommerce.repositories.OrderproductsRepository;
import com.example.fakecommerce.repositories.ProductRepository;
import com.example.fakecommerce.schema.Order;
import com.example.fakecommerce.schema.OrderProducts;
import com.example.fakecommerce.schema.OrderStatus;
import com.example.fakecommerce.schema.Product;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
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

    public GetOrderResponseDto getOrderById(Long id) {
        Order order = orderRespository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        return orderAdapter.mapToGetOrderResponseDto(order);
    }

    public void deleteOrder(Long id) {
        Order order = orderRespository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        orderRespository.delete(order);
    }


    @Transactional
    public GetOrderResponseDto createOrder(CreateOrderRequestDto createOrderRequestDTO) {
        Order order = Order.builder()
                        .orderStatus(OrderStatus.PENDING)
                        .build();

        orderRespository.save(order);

        if(createOrderRequestDTO.getOrderItems() != null) {
            List<Long> productIds = createOrderRequestDTO.getOrderItems().stream().map(item -> item.getProductId()).collect(Collectors.toList());

            List<Product> products = productRepository.findAllById(productIds);

            Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, Function.identity()));

            for(Long id : productIds) {
                if(!productMap.containsKey(id)) {
                    log.error("Product not found with id: " + id);
                    throw new ResourceNotFoundException("Product not found with id: " + id);
                }
            }


            List<OrderProducts> orderProducts = new ArrayList<>();

            for(var itemDto : createOrderRequestDTO.getOrderItems()) {
                Product product = productMap.get(itemDto.getProductId());

                orderProducts.add(OrderProducts.builder()
                                                .order(order)
                                                .product(product)
                                                .quantity(itemDto.getQuantity() != null ? itemDto.getQuantity() : 1)
                                                .build());
                                                
            }

            orderproductsRepository.saveAll(orderProducts);
        }

        return orderAdapter.mapToGetOrderResponseDto(order);
    }

    @Transactional
    public GetOrderResponseDto updateOrder(Long id, UpdateOrderRequestDto updateOrderRequestDto) {
        Order order = orderRespository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        
        if(updateOrderRequestDto.getStatus() != null) {
            order.setOrderStatus(updateOrderRequestDto.getStatus());
            orderRespository.save(order);
        }

        if(updateOrderRequestDto.getOrderItems() != null) {
            List<Long> productIds = updateOrderRequestDto.getOrderItems().stream().map(item -> item.getProductId()).collect(Collectors.toList());

            List<Product> products = productRepository.findAllById(productIds);

            Map<Long, Product> productMap = products.stream().collect(Collectors.toMap(Product::getId, Function.identity()));
            
            for(var pid : productIds) {
                if(!productMap.containsKey(pid)) {
                    throw new ResourceNotFoundException("Product not found with id: " + pid);
                }
            }

            List<OrderProducts> toSave = new ArrayList<>();
            List<OrderProducts> toDelete = new ArrayList<>();

            Map<Long, OrderProducts> existingItems = orderproductsRepository.findByOrderId(order.getId())
                .stream().collect(Collectors.toMap(op -> op.getProduct().getId(), Function.identity()));

            for(OrderItemActionDto itemAction : updateOrderRequestDto.getOrderItems()) {
                Product product = productMap.get(itemAction.getProductId());

                OrderProducts existing = existingItems.get(product.getId());

                switch(itemAction.getAction()) {
                    case ADD -> {
                        if(existing != null) {
                            int addQty = (itemAction.getQuantity() != null ? itemAction.getQuantity() : 1);
                            existing.setQuantity(existing.getQuantity() + addQty);
                            toSave.add(existing);
                        } else {
                            OrderProducts newItem = OrderProducts
                                                    .builder()
                                                    .order(order)
                                                    .product(product)
                                                    .quantity(itemAction.getQuantity() != null ? itemAction.getQuantity() : 1)
                                                    .build();
                            existingItems.put(product.getId(), newItem);
                            toSave.add(newItem);
                        }
                    }
                    case REMOVE -> {
                        if(existing == null) {
                            throw new ResourceNotFoundException("Product not found with id: " + product.getId());
                        }
                        toDelete.add(existing);
                        existingItems.remove(product.getId());
                    }
                    case INCREMENT -> {
                        if(existing == null) {
                            throw new ResourceNotFoundException("Product not found with id: " + product.getId());
                        }
                        existing.setQuantity(existing.getQuantity() + 1);
                        toSave.add(existing);

                    }
                    case DECREMENT -> {
                        if(existing == null) {
                            throw new ResourceNotFoundException("Product not found with id: " + product.getId());
                        }
                        if(existing.getQuantity() <= 1) {
                            toDelete.add(existing);
                            existingItems.remove(product.getId());
                        } else {
                            existing.setQuantity(existing.getQuantity() - 1);
                            toSave.add(existing);
                        }

                        
                    }
                }
                
            }

            if(!toSave.isEmpty()) {
                orderproductsRepository.saveAll(toSave);
            }
            if(!toDelete.isEmpty()) {
                orderproductsRepository.deleteAll(toDelete);
            }
            
        }

        return orderAdapter.mapToGetOrderResponseDto(order);

    } // TODO: Add controller for create and update order and test the api

    // public GetOrderSummaryResponseDto getOrderSummary(Long id) {

    //     Order order = orderRespository.findById(id)
    //         .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

    //     List<OrderProducts> orderProducts = orderproductsRepository.findByOrderWithProduct(order);

    //     List<OrderItemResponseDto> items = orderAdapter.mapToOrderItemResponseDto(orderProducts);

    //     int totalItems = orderProducts.stream().mapToInt(OrderProducts::getQuantity).sum();

    //     BigDecimal totalPrice = orderProducts.stream().map(op -> op.getProduct().getPrice().multiply(BigDecimal.valueOf(op.getQuantity())))
    //     .reduce(BigDecimal.ZERO, BigDecimal::add);

    //     return GetOrderSummaryResponseDto.builder()
    //         .id(order.getId())
    //         .status(order.getStatus())
    //         .items(items)
    //         .totalItems(totalItems)
    //         .totalPrice(totalPrice)
    //         .createdAt(order.getCreatedAt())
    //         .updatedAt(order.getUpdatedAt())
    //         .build();
        
    // }
}