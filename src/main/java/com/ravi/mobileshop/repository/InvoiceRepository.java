package com.ravi.mobileshop.repository;

import com.ravi.mobileshop.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findTopByOrderByIdDesc();
}
