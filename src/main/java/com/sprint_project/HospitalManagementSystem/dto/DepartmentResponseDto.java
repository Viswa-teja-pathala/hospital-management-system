package com.sprint_project.HospitalManagementSystem.dto;

import java.util.List;

public record DepartmentResponseDto(
    Long id,
    String name,
    List<Long> doctorIds
) {}
