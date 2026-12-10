package com.sprint_project.HospitalManagementSystem.repository;

import com.sprint_project.HospitalManagementSystem.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.Repository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
}