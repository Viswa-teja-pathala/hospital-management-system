package com.sprint_project.HospitalManagementSystem.service.implementation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sprint_project.HospitalManagementSystem.dto.InsuranceResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Insurance;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.InsuranceRepository;
import com.sprint_project.HospitalManagementSystem.repository.PatientRepository;
import com.sprint_project.HospitalManagementSystem.service.InsuranceService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class InsuranceServiceImplementation implements InsuranceService {

    @Autowired
    private InsuranceRepository insuranceRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Override
    public InsuranceResponseDto assignInsuranceToPatient(Long patientId, Insurance insurance) {
    	Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
    	if (insurance.getValidUntil().isBefore(LocalDate.now().plusMonths(6))) {
    	    throw new IllegalArgumentException("Insurance must be valid for at least 6 months.");
    	}
	    if (patient.getInsurance() != null) {
	        // Update existing insurance
	        Insurance existingInsurance = patient.getInsurance();
	        existingInsurance.setPolicyNumber(insurance.getPolicyNumber());
	        existingInsurance.setProvider(insurance.getProvider());
	        existingInsurance.setValidUntil(insurance.getValidUntil());
	        return mapToDto(insuranceRepository.save(existingInsurance));
	    } else {
	        // Assign new insurance
	        insurance.setPatient(patient);
	        patient.setInsurance(insurance);
	        return mapToDto(insuranceRepository.save(insurance));
	    }

    }

    @Override
    public InsuranceResponseDto getInsuranceByPatientId(Long patientId) {
        Insurance insurance = insuranceRepository.findByPatientId(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found for patient"));
        return mapToDto(insurance);
    }

    @Override
    public InsuranceResponseDto updateInsurance(Long patientId, Insurance updatedInsurance) {
        Insurance existing = insuranceRepository.findByPatientId(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found for patient"));
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        existing.setPolicyNumber(updatedInsurance.getPolicyNumber());
        existing.setProvider(updatedInsurance.getProvider());
        existing.setValidUntil(updatedInsurance.getValidUntil());
        existing.setPatient(patient);
        Insurance saved = insuranceRepository.save(existing);
        return mapToDto(saved);
    }

    @Override
    public InsuranceResponseDto getByPolicyNumber(String policyNumber) {
        Insurance insurance = insuranceRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found with policy number"));
        return mapToDto(insurance);
    }


    
    
    @Override
    public List<InsuranceResponseDto> getAllInsurances() {
        return insuranceRepository.findAll().stream()
                .map(this::mapToDto)
                .toList();
    }
     
    @Override
    public void deleteInsuranceByPatientId(Long patientId) {
        Insurance insurance = insuranceRepository.findByPatientId(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Insurance not found for patient ID: " + patientId));
     
        Patient patient = insurance.getPatient();
        patient.setInsurance(null); // Break bidirectional link
        patientRepository.save(patient);
     
        insuranceRepository.delete(insurance);
    }
    
    
    

    private InsuranceResponseDto mapToDto(Insurance insurance) {
        return new InsuranceResponseDto(
                insurance.getId(),
                insurance.getPolicyNumber(),
                insurance.getValidUntil(),
                insurance.getPatient().getId()
        );
    }
}