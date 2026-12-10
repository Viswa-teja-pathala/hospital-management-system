package com.sprint_project.HospitalManagementSystem.dto;

import java.time.LocalDate;

import java.time.LocalTime;

//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotNull;
//import jakarta.validation.constraints.Size;

public record AppointmentResponseDto(
	    Long id,
	    Long patientId,
	    Long doctorId,
	    String reason) {
	
}