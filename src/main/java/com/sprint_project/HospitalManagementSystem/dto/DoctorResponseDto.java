package com.sprint_project.HospitalManagementSystem.dto;

public record DoctorResponseDto(
        Long id,
        String name,
        String specialization,
        Long departmentId
) {}
