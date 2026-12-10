package com.sprint_project.HospitalManagementSystem;

import com.sprint_project.HospitalManagementSystem.controller.InsuranceController;
import com.sprint_project.HospitalManagementSystem.dto.InsuranceResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Insurance;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.service.InsuranceService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsuranceControllerTest {

    @InjectMocks
    private InsuranceController insuranceController;

    @Mock
    private InsuranceService insuranceService;

    private Insurance insurance;
    private InsuranceResponseDto insuranceDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        Patient patient = new Patient();
        patient.setId(100L);

        insurance = new Insurance();
        insurance.setId(1L);
        insurance.setPolicyNumber("POL123456");
        insurance.setProvider("HealthSecure");
        insurance.setValidUntil(LocalDate.of(2026, 12, 31));
        insurance.setPatient(patient);

        insuranceDto = new InsuranceResponseDto(
                1L,
                "POL123456",
                LocalDate.of(2026, 12, 31),
                100L
        );
    }

    @Test
    void testAssignInsuranceToPatient_Success() {
        when(insuranceService.assignInsuranceToPatient(100L, insurance)).thenReturn(insuranceDto);

        ResponseEntity<InsuranceResponseDto> response = insuranceController.assignInsuranceToPatient(100L, insurance);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("POL123456", response.getBody().policyNumber());
        assertEquals(100L, response.getBody().patientId());
    }

    @Test
    void testAssignInsuranceToPatient_NullInsurance() {
        when(insuranceService.assignInsuranceToPatient(100L, null))
                .thenThrow(new NullPointerException("Insurance cannot be null"));

        assertThrows(NullPointerException.class, () ->
                insuranceController.assignInsuranceToPatient(100L, null));
    }

    @Test
    void testGetInsuranceByPatientId_Success() {
        when(insuranceService.getInsuranceByPatientId(100L)).thenReturn(insuranceDto);

        ResponseEntity<InsuranceResponseDto> response = insuranceController.getInsuranceByPatientId(100L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("POL123456", response.getBody().policyNumber());
    }

    @Test
    void testGetInsuranceByPatientId_NotFound() {
        when(insuranceService.getInsuranceByPatientId(999L))
                .thenThrow(new RuntimeException("Insurance not found"));

        assertThrows(RuntimeException.class, () ->
                insuranceController.getInsuranceByPatientId(999L));
    }

    @Test
    void testUpdateInsurance_Success() {
        when(insuranceService.updateInsurance(100L, insurance)).thenReturn(insuranceDto);

        ResponseEntity<InsuranceResponseDto> response = insuranceController.updateInsurance(100L, insurance);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("POL123456", response.getBody().policyNumber());
    }

    @Test
    void testUpdateInsurance_InvalidPatientId() {
        when(insuranceService.updateInsurance(999L, insurance))
                .thenThrow(new RuntimeException("Patient not found"));

        assertThrows(RuntimeException.class, () ->
                insuranceController.updateInsurance(999L, insurance));
    }

    @Test
    void testGetByPolicyNumber_Success() {
        when(insuranceService.getByPolicyNumber("POL123456")).thenReturn(insuranceDto);

        ResponseEntity<InsuranceResponseDto> response = insuranceController.getByPolicyNumber("POL123456");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("POL123456", response.getBody().policyNumber());
    }

    @Test
    void testGetByPolicyNumber_NotFound() {
        when(insuranceService.getByPolicyNumber("INVALID123"))
                .thenThrow(new RuntimeException("Policy not found"));

        assertThrows(RuntimeException.class, () ->
                insuranceController.getByPolicyNumber("INVALID123"));
    }
    
    @Test
    void testGetAllInsurances_Success() {
        InsuranceResponseDto dto1 = new InsuranceResponseDto(1L, "POL123456", LocalDate.of(2026, 12, 31), 100L);
        InsuranceResponseDto dto2 = new InsuranceResponseDto(2L, "POL654321", LocalDate.of(2025, 6, 30), 101L);

        when(insuranceService.getAllInsurances()).thenReturn(List.of(dto1, dto2));

        ResponseEntity<List<InsuranceResponseDto>> response = insuranceController.getAllInsurances();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertEquals("POL123456", response.getBody().get(0).policyNumber());
        assertEquals("POL654321", response.getBody().get(1).policyNumber());
    }
    
    @Test
    void testDeleteInsuranceByPatientId_Success() {
        doNothing().when(insuranceService).deleteInsuranceByPatientId(100L);

        ResponseEntity<Void> response = insuranceController.deleteInsuranceByPatientId(100L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(insuranceService, times(1)).deleteInsuranceByPatientId(100L);
    }
    
    @Test
    void testDeleteInsuranceByPatientId_NotFound() {
        doThrow(new RuntimeException("Insurance not found")).when(insuranceService).deleteInsuranceByPatientId(999L);

        assertThrows(RuntimeException.class, () -> insuranceController.deleteInsuranceByPatientId(999L));
    }
}