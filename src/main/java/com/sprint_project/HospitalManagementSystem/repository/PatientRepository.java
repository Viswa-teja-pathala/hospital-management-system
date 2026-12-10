package com.sprint_project.HospitalManagementSystem.repository;

import com.sprint_project.HospitalManagementSystem.entity.Patient;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    // Add custom queries if needed
}