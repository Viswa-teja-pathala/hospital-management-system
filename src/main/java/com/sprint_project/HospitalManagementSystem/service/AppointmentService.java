package com.sprint_project.HospitalManagementSystem.service;

import java.util.List;


import com.sprint_project.HospitalManagementSystem.dto.AppointmentResponseDto;
import com.sprint_project.HospitalManagementSystem.entity.Appointment;

public interface AppointmentService {

    AppointmentResponseDto getAppointment(Long id);
    
    AppointmentResponseDto bookAppointment(Long patientId,Appointment appointment);
    
    AppointmentResponseDto updateAppointment(Long id, Appointment appointment);
    
    List<AppointmentResponseDto> getAllAppointments();

    void cancelAppointment(Long id);

    List<AppointmentResponseDto> getAppointmentsByPatient(Long patientId);

    List<AppointmentResponseDto> getAppointmentsByDoctor(Long doctorId);
}