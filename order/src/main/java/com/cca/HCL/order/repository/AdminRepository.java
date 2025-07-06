package com.cca.HCL.order.repository;

import com.cca.HCL.order.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {
}
