package com.sprint_project.HospitalManagementSystem.service.implementation;

import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.PatientResponseDto;
import com.sprint_project.HospitalManagementSystem.dto.PrescriptionResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.entity.Prescription;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.PatientRepository;
import com.sprint_project.HospitalManagementSystem.repository.PrescriptionRepository;
import com.sprint_project.HospitalManagementSystem.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PatientServiceImplementation implements PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Override
    public PatientResponseDto registerPatient(Patient patient) {
        patient.setCreatedAt(LocalDateTime.now());
        if (patient.getBirthDate().isBefore(LocalDate.now().minusYears(70))) {
            throw new IllegalArgumentException("Birth date cannot be more than 70 years ago.");
        }

        if (patient.getInsurance() != null) {
            patient.getInsurance().setPatient(patient); // optional, if bidirectional
        }

        Patient saved = patientRepository.save(patient);
        return mapToDto(saved);
    }

    @Override
    public PatientResponseDto getPatientById(Long id) {
        Patient patient = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return mapToDto(patient);
    }

    @Override
    public PatientResponseDto updatePatient(Long id, Patient updatedPatient) {
        Patient existing = patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));

        existing.setName(updatedPatient.getName());
        existing.setEmail(updatedPatient.getEmail());
        existing.setGender(updatedPatient.getGender());
        existing.setBirthDate(updatedPatient.getBirthDate());
        existing.setBloodGroup(updatedPatient.getBloodGroup());
        //existing.setInsurance(updatedPatient.getInsurance());

        Patient saved = patientRepository.save(existing);
        return mapToDto(saved);
    }

    @Override
    public List<AppointmentResponseDto> getPatientAppointments(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return patient.getAppointments().stream()
                .map(app -> new AppointmentResponseDto(
                        app.getId(),
                        app.getPatient().getId(),
                        app.getDoctor().getId(),
                        app.getReason()))
                .collect(Collectors.toList());
    }

    @Override
    public List<PrescriptionResponseDto> getPatientPrescriptions(Long patientId) {
        List<Prescription> prescriptions = prescriptionRepository.findByAppointment_Patient_Id(patientId);
        return prescriptions.stream()
                .map(pres -> new PrescriptionResponseDto(
                        pres.getId(),
                        pres.getMedicationName(),
                        pres.getFrequency(),
                        pres.getAppointment().getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<PatientResponseDto> getAllPatients(int page, int size) {
        return patientRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private PatientResponseDto mapToDto(Patient patient) {
        return new PatientResponseDto(
                patient.getId(),
                patient.getName(),
                patient.getEmail(),
                patient.getGender(),
                patient.getInsurance() != null ? patient.getInsurance().getId() : null
        );
    }
}