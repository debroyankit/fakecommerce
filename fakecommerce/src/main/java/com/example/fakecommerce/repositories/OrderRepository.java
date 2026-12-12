package com.example.fakecommerce.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.fakecommerce.schema.Order;

public interface OrderRepository extends JpaRepository<Order,Long>{

    
}


