package com.sprint_project.HospitalManagementSystem.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.sprint_project.HospitalManagementSystem.entity.Insurance;

import java.util.Optional;

public interface InsuranceRepository extends JpaRepository<Insurance, Long> {
    Optional<Insurance> findByPolicyNumber(String policyNumber);
    Optional<Insurance> findByPatientId(Long patientId);
}