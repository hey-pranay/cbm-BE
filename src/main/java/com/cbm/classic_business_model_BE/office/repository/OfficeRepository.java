package com.cbm.classic_business_model_BE.office.repository;

import com.cbm.classic_business_model_BE.office.entity.Office;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

@Repository
public interface OfficeRepository
        extends JpaRepository<Office, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Office> findFirstByOrderByOfficeCodeAsc();
}

