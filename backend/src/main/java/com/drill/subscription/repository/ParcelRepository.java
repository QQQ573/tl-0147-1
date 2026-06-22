package com.drill.subscription.repository;

import com.drill.subscription.entity.Parcel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    List<Parcel> findByOrderId(Long orderId);
    List<Parcel> findByStatusIn(List<String> statuses);

    @Query("SELECT p FROM Parcel p JOIN Order o ON p.orderId = o.id WHERE o.userId = :userId AND p.status IN :statuses")
    List<Parcel> findInTransitByUserId(Long userId, List<String> statuses);
}
