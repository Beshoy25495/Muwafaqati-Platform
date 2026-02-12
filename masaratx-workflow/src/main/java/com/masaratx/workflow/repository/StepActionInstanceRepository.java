package com.masaratx.workflow.repository;

import com.masaratx.workflow.entity.StepActionInstance;
import com.masaratx.workflow.entity.StepInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StepActionInstanceRepository extends JpaRepository<StepActionInstance, Long> {
    List<StepActionInstance> findByStepInstance(StepInstance stepInstance);
}

