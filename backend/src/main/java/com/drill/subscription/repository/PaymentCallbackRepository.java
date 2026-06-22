package com.drill.subscription.repository;

import com.drill.subscription.entity.PaymentCallback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentCallbackRepository extends JpaRepository<PaymentCallback, Long> {
    Optional<PaymentCallback> findByOutTradeNo(String outTradeNo);
    boolean existsByOutTradeNo(String outTradeNo);
}
