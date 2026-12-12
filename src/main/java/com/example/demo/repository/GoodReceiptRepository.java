// repository/GoodReceiptRepository.java
package com.example.demo.repository;

import com.example.demo.model.GoodReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GoodReceiptRepository extends JpaRepository<GoodReceipt, Long> {
}