package com.pos.repository;

import com.pos.domain.StoreStatus;
import com.pos.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreRepository extends JpaRepository<Store, Long> {

    long countByStatus(StoreStatus status);
}
