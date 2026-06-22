package com.drill.subscription.repository;

import com.drill.subscription.entity.ProgressReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressReportRepository extends JpaRepository<ProgressReport, Long> {
    List<ProgressReport> findByCanvasIdOrderByReportDateDesc(Long canvasId);
    Optional<ProgressReport> findFirstByCanvasIdOrderByReportDateDesc(Long canvasId);

    @Query("SELECT MAX(p.completedRows) FROM ProgressReport p WHERE p.canvasId = :canvasId")
    Integer findMaxCompletedRowsByCanvasId(Long canvasId);
}
