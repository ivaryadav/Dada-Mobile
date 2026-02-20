package com.ravi.mobileshop.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ravi.mobileshop.entity.Phone;

public interface PhoneRepository extends JpaRepository<Phone, Long> {
}
