package com.drill.subscription.repository;

import com.drill.subscription.entity.DrillPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DrillPackageRepository extends JpaRepository<DrillPackage, Long> {
    Optional<DrillPackage> findByPackageNo(String packageNo);
    List<DrillPackage> findByCanvasId(Long canvasId);
    List<DrillPackage> findByCanvasIdAndStatus(Long canvasId, String status);
    List<DrillPackage> findByIdIn(List<Long> ids);
}
