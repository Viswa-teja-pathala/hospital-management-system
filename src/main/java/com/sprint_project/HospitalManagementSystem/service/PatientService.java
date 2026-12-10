package com.sprint_project.HospitalManagementSystem.service;

import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.PatientResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.PrescriptionResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.entity.Prescription;

import java.util.List;
import java.util.Optional;


public interface PatientService {

    PatientResponseDto registerPatient(Patient patient);

   PatientResponseDto getPatientById(Long id);

    PatientResponseDto updatePatient(Long id, Patient updatedPatient);

    //void deletePatient(Long id);

    List<AppointmentResponseDto> getPatientAppointments(Long patientId);

    List<PrescriptionResponseDto> getPatientPrescriptions(Long patientId);

    List<PatientResponseDto> getAllPatients(int page, int size);
} 