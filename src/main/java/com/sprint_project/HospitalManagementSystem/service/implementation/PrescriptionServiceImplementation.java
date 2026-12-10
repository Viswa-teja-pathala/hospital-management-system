package com.sprint_project.HospitalManagementSystem.service.implementation;


import com.sprint_project.HospitalManagementSystem.dto.PrescriptionResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;

import com.sprint_project.HospitalManagementSystem.entity.Prescription;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.AppointmentRepository;
import com.sprint_project.HospitalManagementSystem.repository.PatientRepository;
import com.sprint_project.HospitalManagementSystem.repository.PrescriptionRepository;
import com.sprint_project.HospitalManagementSystem.service.PrescriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.*;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PrescriptionServiceImplementation implements PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Override
    public PrescriptionResponseDto createPrescription(Long appointmentId, Prescription prescription) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        prescription.setAppointment(appointment);
        Prescription saved = prescriptionRepository.save(prescription);
        return mapToDto(saved);
    }

    @Override
    public PrescriptionResponseDto getPrescriptionById(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found"));
        return mapToDto(prescription);
    }

    @Override
    public PrescriptionResponseDto updatePrescription(Long id, Prescription updatedPrescription) {
        Prescription existing = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found"));

        existing.setMedicationName(updatedPrescription.getMedicationName());
        existing.setDosage(updatedPrescription.getDosage());
        existing.setFrequency(updatedPrescription.getFrequency());
        existing.setIssueDate(updatedPrescription.getIssueDate());
        existing.setDurationInDays(updatedPrescription.getDurationInDays());

        Prescription saved = prescriptionRepository.save(existing);
        return mapToDto(saved);
    }

    @Override
    public void deletePrescription(Long id) {
        if (!prescriptionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Prescription not found");
        }
        prescriptionRepository.deleteById(id);
    }

    @Override
    public List<PrescriptionResponseDto> getPrescriptionsByPatient(Long patientId) {
        return prescriptionRepository.findByAppointment_Patient_Id(patientId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private PrescriptionResponseDto mapToDto(Prescription prescription) {
        return new PrescriptionResponseDto(
                prescription.getId(),
                prescription.getMedicationName(),
                prescription.getFrequency(),
                prescription.getAppointment().getId()
        );
    }

}