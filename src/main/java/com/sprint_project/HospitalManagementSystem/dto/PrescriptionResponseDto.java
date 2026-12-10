package com.sprint_project.HospitalManagementSystem.dto;

public record PrescriptionResponseDto(
	    Long id,
	    String medicationName,
	    String frequency,
	    Long appointmentId
	) {
		
	}