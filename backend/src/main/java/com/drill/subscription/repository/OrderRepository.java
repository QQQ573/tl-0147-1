package com.drill.subscription.repository;

import com.drill.subscription.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOutTradeNo(String outTradeNo);
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
}
