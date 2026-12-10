package com.sprint_project.HospitalManagementSystem.dto;

public record PatientResponseDto(
	    Long id,
	    String name,
	    String email,
	    String gender,
	    Long insuranceId
	) {}