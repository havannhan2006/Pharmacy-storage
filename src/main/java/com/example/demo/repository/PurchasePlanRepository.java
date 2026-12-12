package com.example.demo.repository;

import com.example.demo.model.PurchasePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PurchasePlanRepository extends JpaRepository<PurchasePlan, Long> {
    List<PurchasePlan> findByStatusIgnoreCase(String status);
}