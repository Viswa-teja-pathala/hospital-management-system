
package com.sprint_project.HospitalManagementSystem.service;

import com.sprint_project.HospitalManagementSystem.dto.PrescriptionResponseDto;
//import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.entity.Prescription;

import java.util.List;


public interface PrescriptionService {
    PrescriptionResponseDto createPrescription(Long appointmentId, Prescription prescription);
    PrescriptionResponseDto getPrescriptionById(Long id);
    PrescriptionResponseDto updatePrescription(Long id, Prescription prescription);
    void deletePrescription(Long id);
    List<PrescriptionResponseDto> getPrescriptionsByPatient(Long patientId);
}