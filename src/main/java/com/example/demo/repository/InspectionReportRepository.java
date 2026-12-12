// repository/InspectionReportRepository.java
package com.example.demo.repository;

import com.example.demo.model.InspectionReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InspectionReportRepository extends JpaRepository<InspectionReport, Long> {
}