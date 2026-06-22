package com.drill.subscription.repository;

import com.drill.subscription.entity.Canvas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CanvasRepository extends JpaRepository<Canvas, Long> {
    Optional<Canvas> findByCanvasCode(String canvasCode);
    List<Canvas> findByUserId(Long userId);
    List<Canvas> findByUserIdAndStatus(Long userId, String status);
}
