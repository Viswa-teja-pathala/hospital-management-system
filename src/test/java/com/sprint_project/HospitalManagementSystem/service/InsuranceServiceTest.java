package com.sprint_project.HospitalManagementSystem.service;

import com.sprint_project.HospitalManagementSystem.dto.InsuranceResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Insurance;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.InsuranceRepository;
import com.sprint_project.HospitalManagementSystem.repository.PatientRepository;
import com.sprint_project.HospitalManagementSystem.service.implementation.InsuranceServiceImplementation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsuranceServiceTest {

    @Mock
    private InsuranceRepository insuranceRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private InsuranceServiceImplementation insuranceService;

    private Patient patient;
    private Insurance insurance;

    @BeforeEach
    void setUp() {
        patient = new Patient();
        patient.setId(100L);

        insurance = new Insurance();
        insurance.setId(1L);
        insurance.setPolicyNumber("POL123456");
        insurance.setProvider("HealthSecure");
        insurance.setValidUntil(LocalDate.now().plusMonths(7));
        insurance.setPatient(patient);
    }

    @Test
    void testAssignInsuranceToPatient_NewAssignment() {
        when(patientRepository.findById(100L)).thenReturn(Optional.of(patient));
        when(insuranceRepository.save(insurance)).thenReturn(insurance);

        InsuranceResponseDto response = insuranceService.assignInsuranceToPatient(100L, insurance);

        assertEquals("POL123456", response.policyNumber());
        assertEquals(100L, response.patientId());
    }

    @Test
    void testAssignInsuranceToPatient_UpdateExisting() {
        // Existing insurance already assigned to patient
        Insurance existing = new Insurance();
        existing.setId(1L);
        existing.setPolicyNumber("OLD123");
        existing.setProvider("OldProvider");
        existing.setValidUntil(LocalDate.now().plusMonths(6));

        patient.setInsurance(existing);

        // Incoming insurance with updated values
        Insurance updatedInsurance = new Insurance();
        updatedInsurance.setPolicyNumber("NEW456");
        updatedInsurance.setProvider("NewProvider");
        updatedInsurance.setValidUntil(LocalDate.now().plusMonths(8));

        // Mock repository behavior
        when(patientRepository.findById(100L)).thenReturn(Optional.of(patient));

        // Simulate save returning the updated insurance
        Insurance savedInsurance = new Insurance();
        savedInsurance.setId(1L);
        savedInsurance.setPolicyNumber("NEW456");
        savedInsurance.setProvider("NewProvider");
        savedInsurance.setValidUntil(LocalDate.now().plusMonths(8));
        savedInsurance.setPatient(patient);

        when(insuranceRepository.save(any(Insurance.class))).thenReturn(savedInsurance);

        // Execute
        InsuranceResponseDto response = insuranceService.assignInsuranceToPatient(100L, updatedInsurance);

        // Verify
        assertEquals(1L, response.id());
        assertEquals("NEW456", response.policyNumber());
        assertEquals(LocalDate.now().plusMonths(8), response.validUntil());
        assertEquals(100L, response.patientId());
    }

    @Test
    void testAssignInsuranceToPatient_PatientNotFound() {
        when(patientRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                insuranceService.assignInsuranceToPatient(999L, insurance));
    }

    @Test
    void testGetInsuranceByPatientId_Success() {
        when(insuranceRepository.findByPatientId(100L)).thenReturn(Optional.of(insurance));

        InsuranceResponseDto response = insuranceService.getInsuranceByPatientId(100L);

        assertEquals("POL123456", response.policyNumber());
        assertEquals(100L, response.patientId());
    }

    @Test
    void testGetInsuranceByPatientId_NotFound() {
        when(insuranceRepository.findByPatientId(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                insuranceService.getInsuranceByPatientId(999L));
    }

    @Test
    void testUpdateInsurance_Success() {
        when(insuranceRepository.findByPatientId(100L)).thenReturn(Optional.of(insurance));
        when(patientRepository.findById(100L)).thenReturn(Optional.of(patient));
        when(insuranceRepository.save(any(Insurance.class))).thenReturn(insurance);

        InsuranceResponseDto response = insuranceService.updateInsurance(100L, insurance);

        assertEquals("POL123456", response.policyNumber());
        assertEquals(100L, response.patientId());
    }

    @Test
    void testUpdateInsurance_InsuranceNotFound() {
        when(insuranceRepository.findByPatientId(100L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                insuranceService.updateInsurance(100L, insurance));
    }

    @Test
    void testUpdateInsurance_PatientNotFound() {
        when(insuranceRepository.findByPatientId(100L)).thenReturn(Optional.of(insurance));
        when(patientRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                insuranceService.updateInsurance(100L, insurance));
    }

    @Test
    void testGetByPolicyNumber_Success() {
        when(insuranceRepository.findByPolicyNumber("POL123456")).thenReturn(Optional.of(insurance));

        InsuranceResponseDto response = insuranceService.getByPolicyNumber("POL123456");

        assertEquals("POL123456", response.policyNumber());
        assertEquals(100L, response.patientId());
    }

    @Test
    void testGetByPolicyNumber_NotFound() {
        when(insuranceRepository.findByPolicyNumber("INVALID")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                insuranceService.getByPolicyNumber("INVALID"));
    }
    
    @Test
    void testGetAllInsurances_Success() {
        Insurance insurance2 = new Insurance();
        insurance2.setId(2L);
        insurance2.setPolicyNumber("POL654321");
        insurance2.setProvider("MediCare");
        insurance2.setValidUntil(LocalDate.of(2025, 6, 30));
        insurance2.setPatient(patient);

        List<Insurance> insuranceList = List.of(insurance, insurance2);

        when(insuranceRepository.findAll()).thenReturn(insuranceList);

        List<InsuranceResponseDto> responseList = insuranceService.getAllInsurances();

        assertEquals(2, responseList.size());
        assertEquals("POL123456", responseList.get(0).policyNumber());
        assertEquals("POL654321", responseList.get(1).policyNumber());
    }
    
    @Test
    void testDeleteInsuranceByPatientId_Success() {
        when(insuranceRepository.findByPatientId(100L)).thenReturn(Optional.of(insurance));
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);

        assertDoesNotThrow(() -> insuranceService.deleteInsuranceByPatientId(100L));

        verify(patientRepository, times(1)).save(patient);
        verify(insuranceRepository, times(1)).delete(insurance);
    }
    
    @Test
    void testDeleteInsuranceByPatientId_NotFound() {
        when(insuranceRepository.findByPatientId(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                insuranceService.deleteInsuranceByPatientId(999L));
    }
    
    
}