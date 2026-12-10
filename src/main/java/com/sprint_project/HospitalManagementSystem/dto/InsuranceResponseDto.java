package com.sprint_project.HospitalManagementSystem.dto;

import java.time.LocalDate;


public record InsuranceResponseDto(
	    Long id,
	    String policyNumber,
	    LocalDate validUntil,
	    Long patientId
	) {}