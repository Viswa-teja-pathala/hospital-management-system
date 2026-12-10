package com.sprint_project.HospitalManagementSystem.service;

import java.util.List;

import com.sprint_project.HospitalManagementSystem.dto.DepartmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.DoctorResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Department;


public interface DepartmentService {

    // Create a new department
    DepartmentResponseDto createDepartment(Department department);

    // Update department name
    DepartmentResponseDto updateDepartment(Long id, Department department);

    // Get department by ID
    DepartmentResponseDto getDepartmentById(Long id);

    // Get all departments
    List<DepartmentResponseDto> getAllDepartments();

    // Get all doctors in a department
    List<DoctorResponseDto> getDoctorsInDepartment(Long departmentId);
}