package com.sprint_project.HospitalManagementSystem.service.implementation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;
import com.sprint_project.HospitalManagementSystem.entity.Doctor;
import com.sprint_project.HospitalManagementSystem.entity.Patient;
import com.sprint_project.HospitalManagementSystem.exceptions.InvalidCredentialsException;
import com.sprint_project.HospitalManagementSystem.exceptions.ResourceNotFoundException;
import com.sprint_project.HospitalManagementSystem.repository.AppointmentRepository;
import com.sprint_project.HospitalManagementSystem.repository.DoctorRepository;
import com.sprint_project.HospitalManagementSystem.repository.PatientRepository;
import com.sprint_project.HospitalManagementSystem.service.AppointmentService;

@Service
public class AppointmentServiceImplementation implements AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Override
    public AppointmentResponseDto bookAppointment(Long patientId, Appointment appointment) {

    	 if (appointment.getDate() == null || appointment.getTime() == null || appointment.getReason() == null) {
    	        throw new InvalidCredentialsException("Appointment date, time, and reason must be provided.");
    	    }
    	 if (appointment.getDate().isBefore(LocalDate.now())) {
             throw new IllegalArgumentException("Cannot book an appointment for a past date.");
         }
  
        
         LocalTime start = LocalTime.of(9, 0);
         LocalTime end = LocalTime.of(18, 0);
         if (appointment.getTime().isBefore(start) || appointment.getTime().isAfter(end)) {
             throw new IllegalArgumentException("Appointment time must be between 09:00 and 18:00.");
         }

        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));
        appointment.setPatient(patient);

        Long doctorId = appointment.getDoctor().getId();
        Doctor doctor = doctorRepository.findById(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));
        appointment.setDoctor(doctor);

        Appointment savedAppointment = appointmentRepository.save(appointment);
        return mapToDTO(savedAppointment);
    }

    @Override
    public AppointmentResponseDto getAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
        return mapToDTO(appointment);
    }

    @Override
    public List<AppointmentResponseDto> getAllAppointments() {
        return appointmentRepository.findAll()
            .stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public AppointmentResponseDto updateAppointment(Long id, Appointment updatedAppointment) {
        Appointment existingAppointment = appointmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with ID: " + id));

        Long patientId = updatedAppointment.getPatient().getId();
        Patient patient = patientRepository.findById(patientId)
            .orElseThrow(() -> new ResourceNotFoundException("Patient not found with ID: " + patientId));
        existingAppointment.setPatient(patient);

        Long doctorId = updatedAppointment.getDoctor().getId();
        Doctor doctor = doctorRepository.findById(doctorId)
            .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with ID: " + doctorId));
        existingAppointment.setDoctor(doctor);

        existingAppointment.setDate(updatedAppointment.getDate());
        existingAppointment.setTime(updatedAppointment.getTime());
        existingAppointment.setReason(updatedAppointment.getReason());

        Appointment saved = appointmentRepository.save(existingAppointment);
        return mapToDTO(saved);
    }

    @Override
    public List<AppointmentResponseDto> getAppointmentsByPatient(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("Patient not found");
        }
        return appointmentRepository.findByPatientId(patientId)
            .stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public List<AppointmentResponseDto> getAppointmentsByDoctor(Long doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found");
        }
        return appointmentRepository.findByDoctorId(doctorId)
            .stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public void cancelAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Appointment not found");
        }
        appointmentRepository.deleteById(id);
    }

    private AppointmentResponseDto mapToDTO(Appointment appointment) {
        return new AppointmentResponseDto(
            appointment.getId(),
            appointment.getPatient().getId(),
            appointment.getDoctor().getId(),
            appointment.getReason()
        );
    }
}