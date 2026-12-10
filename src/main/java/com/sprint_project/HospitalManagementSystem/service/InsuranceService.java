package com.sprint_project.HospitalManagementSystem.service;

import java.util.List;

import com.sprint_project.HospitalManagementSystem.dto.InsuranceResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Insurance;


public interface InsuranceService {

    InsuranceResponseDto assignInsuranceToPatient(Long patientId, Insurance insurance);

   InsuranceResponseDto getInsuranceByPatientId(Long patientId);

    InsuranceResponseDto updateInsurance(Long patientId, Insurance updatedInsurance);

    //String deleteInsurance(Long patientId);

   InsuranceResponseDto getByPolicyNumber(String policyNumber);
   
   List<InsuranceResponseDto> getAllInsurances();
   
   void deleteInsuranceByPatientId(Long patientId);
}  