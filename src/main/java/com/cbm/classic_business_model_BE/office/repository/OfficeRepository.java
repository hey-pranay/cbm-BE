package com.cbm.classic_business_model_BE.office.repository;

import com.cbm.classic_business_model_BE.office.entity.Office;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfficeRepository
        extends JpaRepository<Office, String> {

}
