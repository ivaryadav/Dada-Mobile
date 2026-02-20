package com.ravi.mobileshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ravi.mobileshop.entity.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long> {
}

