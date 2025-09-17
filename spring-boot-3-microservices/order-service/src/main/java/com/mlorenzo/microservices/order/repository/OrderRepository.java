package com.mlorenzo.microservices.order.repository;

import com.mlorenzo.microservices.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
