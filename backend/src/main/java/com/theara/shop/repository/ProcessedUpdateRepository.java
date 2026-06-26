package com.theara.shop.repository;

import com.theara.shop.entity.ProcessedUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessedUpdateRepository extends JpaRepository<ProcessedUpdate, Long> {
}
