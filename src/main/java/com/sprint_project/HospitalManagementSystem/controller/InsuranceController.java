package com.sprint_project.HospitalManagementSystem.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.sprint_project.HospitalManagementSystem.dto.InsuranceResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Insurance;
import com.sprint_project.HospitalManagementSystem.service.InsuranceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/insurance")
public class InsuranceController {

    @Autowired
    private InsuranceService insuranceService;

    @PostMapping("/assign/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<InsuranceResponseDto> assignInsuranceToPatient(
            @PathVariable Long patientId,
            @Valid @RequestBody Insurance insurance) {
        return ResponseEntity.ok(insuranceService.assignInsuranceToPatient(patientId, insurance));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<InsuranceResponseDto> getInsuranceByPatientId(@PathVariable Long patientId) {
        return ResponseEntity.ok(insuranceService.getInsuranceByPatientId(patientId));
    }

    @PutMapping("/update/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<InsuranceResponseDto> updateInsurance(
            @PathVariable Long patientId,
            @RequestBody Insurance insurance) {
        return ResponseEntity.ok(insuranceService.updateInsurance(patientId, insurance));
    }

    @GetMapping("/policy/{policyNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InsuranceResponseDto> getByPolicyNumber(@PathVariable String policyNumber) {
        return ResponseEntity.ok(insuranceService.getByPolicyNumber(policyNumber));
    }
    
    
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<InsuranceResponseDto>> getAllInsurances() {
        return ResponseEntity.ok(insuranceService.getAllInsurances());
    }
     
    @DeleteMapping("/patient/{patientId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteInsuranceByPatientId(@PathVariable Long patientId) {
        insuranceService.deleteInsuranceByPatientId(patientId);
        return ResponseEntity.noContent().build();
    }
    
}