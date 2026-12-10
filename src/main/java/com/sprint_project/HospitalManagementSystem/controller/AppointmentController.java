package com.sprint_project.HospitalManagementSystem.controller;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.service.AppointmentService;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    // Book a new appointment for a patient
    @PostMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<AppointmentResponseDto> bookingAppointment(@PathVariable Long patientId,@Valid @RequestBody Appointment appointment) {
    	AppointmentResponseDto booked = appointmentService.bookAppointment(patientId, appointment);
        //return ResponseEntity.ok(booked);
    	return ResponseEntity.status(HttpStatus.CREATED).body(booked);
    }

    // Get a specific appointment by ID
    @GetMapping("get/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
    public ResponseEntity<AppointmentResponseDto> getAppointment(@PathVariable Long id) {
    	AppointmentResponseDto dto = appointmentService.getAppointment(id);
       return ResponseEntity.ok(dto);
    	//return ResponseEntity.status(HttpStatus.FOUND).body(dto);
    }
 
    // Get all appointments
    @GetMapping("/getAllAppointment")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AppointmentResponseDto>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    // Update an appointment
    @PutMapping("/update/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<AppointmentResponseDto> updateAppointment(@PathVariable Long id,@RequestBody Appointment appointment) {
        AppointmentResponseDto updated = appointmentService.updateAppointment(id, appointment);
        return ResponseEntity.ok(updated);
    }


    // Get all appointments for a patient
    @GetMapping("/patients/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<List<AppointmentResponseDto>> getAppointmentsByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByPatient(patientId));
    }

    // Get all appointments for a doctor
    @GetMapping("/doctors/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<List<AppointmentResponseDto>> getAppointmentsByDoctor(@PathVariable Long doctorId) {
        return ResponseEntity.ok(appointmentService.getAppointmentsByDoctor(doctorId));
    }
    // Cancel an appointment
    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return ResponseEntity.noContent().build();
    }
}
