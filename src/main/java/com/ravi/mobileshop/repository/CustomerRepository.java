package com.ravi.mobileshop.repository;

import com.ravi.mobileshop.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
