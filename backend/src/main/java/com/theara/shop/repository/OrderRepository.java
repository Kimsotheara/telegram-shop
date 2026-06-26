package com.theara.shop.repository;

import com.theara.shop.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findAllByOrderByIdDesc(Pageable pageable);
    List<Order> findByCustomerIdOrderByIdDesc(Long customerId);
}
