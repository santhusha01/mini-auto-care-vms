package com.miniautocare.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobCardPartRepository extends JpaRepository<JobCardPart, Long> {

    List<JobCardPart> findByJobCardIdOrderByIdAsc(Long jobCardId);
}
